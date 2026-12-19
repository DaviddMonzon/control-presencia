package software.ulpgc.attendance.presenceservice.infrastructure;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.presenceservice.architecture.domain.WorkingTimeLimits;
import software.ulpgc.attendance.presenceservice.architecture.model.Alert;
import software.ulpgc.attendance.presenceservice.architecture.model.Employment;
import software.ulpgc.attendance.presenceservice.architecture.model.Incident;
import software.ulpgc.attendance.presenceservice.architecture.model.IncidentType;
import software.ulpgc.attendance.presenceservice.architecture.ports.EmployeeGateway;
import software.ulpgc.attendance.presenceservice.architecture.usecases.InMemoryAlertStore;
import software.ulpgc.attendance.presenceservice.architecture.usecases.RetrievePresenceUseCase;
import software.ulpgc.attendance.presenceservice.infrastructure.adapters.gateways.InvalidResponseException;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {
    private static final String DAY = "?date=2026-01-05";
    private static final Employment HIRED = new Employment(LocalDate.of(2020, 1, 1), Optional.empty());
    private static final EmployeeGateway EMPLOYEES = new EmployeeGateway() {
        @Override
        public Optional<Employment> employmentOf(String code) {
            return switch (code) {
                case "E-OLD" -> Optional.of(new Employment(LocalDate.of(2020, 1, 1), Optional.of(LocalDate.of(2020, 12, 31))));
                case "E-BAD" -> throw new InvalidResponseException("Employee", new IllegalArgumentException());
                case "E-DOWN" -> throw new UncheckedIOException("Employee service unavailable", new IOException());
                case "E-999" -> Optional.empty();
                default -> Optional.of(HIRED);
            };
        }

        @Override
        public List<String> codes() {
            return List.of("E-001");
        }
    };
    private final RetrievePresenceUseCase presence = new RetrievePresenceUseCase(EMPLOYEES,
            (code, date) -> switch (code) {
                case "E-NONE" -> Optional.empty();
                case "E-GONE" -> Optional.of("deleted");
                case "E-BOOM" -> Optional.of("broken");
                default -> Optional.of("office");
            },
            (id, from, to) -> switch (id) {
                case "office" -> Optional.of(List.of());
                case "deleted" -> Optional.empty();
                default -> throw new RuntimeException("Broken schedule");
            },
            (code, from, to) -> List.of(), Duration.ofMinutes(5), WorkingTimeLimits.statutory(), Clock.systemDefaultZone());
    private final InMemoryAlertStore alerts = new InMemoryAlertStore();
    private final Javalin service = Javalin.create(config -> Main.init(config, EMPLOYEES, presence, alerts)).start(0);
    private final HttpClient client = HttpClient.newHttpClient();

    @AfterEach
    void stopService() {
        service.stop();
    }

    private HttpResponse<String> get(String path) throws Exception {
        return send("GET", path);
    }

    private HttpResponse<String> send(String method, String path) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create("http://localhost:" + service.port() + path))
                .method(method, HttpRequest.BodyPublishers.noBody()).build(), HttpResponse.BodyHandlers.ofString());
    }

    private static void assertError(int status, HttpResponse<String> response) {
        assertEquals(status, response.statusCode());
        assertTrue(response.body().startsWith("{\"error\":\""));
    }

    @Test
    void presenceOfADayAnswers200() throws Exception {
        assertEquals(200, get("/v1/employees/E-001/presence" + DAY).statusCode());
    }

    @Test
    void incidentsCanBeFilteredByType() throws Exception {
        assertEquals("{}", get("/v1/incidents?from=2026-01-05&to=2026-01-05&type=late_arrival&type=ABSENCE").body());
    }

    @Test
    void invalidOrFutureDateAnswers400() throws Exception {
        assertError(400, get("/v1/employees/E-001/presence?date=monday"));
        assertError(400, get("/v1/employees/E-001/presence?date=" + LocalDate.now().plusDays(1)));
        assertError(400, get("/v1/incidents?from=2026-01-05&to=2026-01-05&type=LATE"));
    }

    @Test
    void unknownEmployeeOrMissingScheduleAnswers404() throws Exception {
        assertError(404, get("/v1/employees/E-999/presence" + DAY));
        assertError(404, get("/v1/employees/E-NONE/presence" + DAY));
    }

    @Test
    void formerEmployeeAnswers409() throws Exception {
        assertError(409, get("/v1/employees/E-OLD/presence" + DAY));
    }

    @Test
    void inconsistentOrInvalidDataFromAnotherServiceAnswers502() throws Exception {
        assertError(502, get("/v1/employees/E-GONE/presence" + DAY));
        assertError(502, get("/v1/employees/E-BAD/presence" + DAY));
    }

    @Test
    void unavailableServiceAnswers503() throws Exception {
        assertError(503, get("/v1/employees/E-DOWN/presence" + DAY));
    }

    @Test
    void unexpectedErrorAnswers500() throws Exception {
        HttpResponse<String> response = get("/v1/employees/E-BOOM/presence" + DAY);
        assertEquals(500, response.statusCode());
        assertEquals("{\"error\":\"Internal server error\"}", response.body());
    }

    @Test
    void pendingAlertsAnswer200AndAttendingOneAnswers204() throws Exception {
        alerts.save("a-1", new Alert("E-001", new Incident(IncidentType.LATE_ARRIVAL, LocalDateTime.of(2026, 1, 5, 8, 10))));
        assertEquals("[{\"id\":\"a-1\",\"employee\":\"E-001\",\"type\":\"LATE_ARRIVAL\",\"time\":\"2026-01-05T08:10\"}]",
                get("/v1/alerts").body());
        assertEquals(204, send("DELETE", "/v1/alerts/a-1").statusCode());
        assertEquals("[]", get("/v1/alerts").body());
    }

    @Test
    void unknownAlertAnswers404() throws Exception {
        assertError(404, send("DELETE", "/v1/alerts/a-1"));
    }

    @Test
    void unknownRouteAnswers404AsJson() throws Exception {
        assertError(404, get("/v1/unknown"));
    }

    @Test
    void healthAnswersOk() throws Exception {
        HttpResponse<String> response = get("/health");
        assertEquals(200, response.statusCode());
        assertEquals("OK", response.body());
    }
}
