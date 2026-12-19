package software.ulpgc.attendance.clockingservice.infrastructure;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;
import software.ulpgc.attendance.clockingservice.architecture.model.Employment;
import software.ulpgc.attendance.clockingservice.architecture.ports.EmployeeGateway;
import software.ulpgc.attendance.clockingservice.infrastructure.adapters.gateways.InvalidResponseException;
import software.ulpgc.attendance.clockingservice.infrastructure.adapters.persistence.InMemoryClockingStore;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {
    private static final String KEY = "terminal-key";
    private static final String PERIOD = "?from=2026-01-01T00:00&to=2026-01-02T00:00";
    private static final EmployeeGateway EMPLOYEES = code -> switch (code) {
        case "E-001" -> Optional.of(new Employment("E-001", LocalDate.of(2020, 1, 1), Optional.empty()));
        case "E-OLD" -> Optional.of(new Employment("E-OLD", LocalDate.of(2020, 1, 1), Optional.of(LocalDate.of(2020, 12, 31))));
        case "E-BAD" -> throw new InvalidResponseException("Employee", new IllegalArgumentException());
        case "E-DOWN" -> throw new UncheckedIOException("Employee service unavailable", new IOException());
        default -> Optional.empty();
    };
    private final InMemoryClockingStore store = new InMemoryClockingStore() {
        @Override
        public Map<String, Clocking> all() {
            throw new RuntimeException("Broken store");
        }
    };
    private final Javalin service = Javalin.create(config -> Main.init(config, store, EMPLOYEES, (id, clocking) -> {}, KEY)).start(0);
    private final HttpClient client = HttpClient.newHttpClient();

    @AfterEach
    void stopService() {
        service.stop();
    }

    private HttpResponse<String> send(String method, String path, String body) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create("http://localhost:" + service.port() + path))
                .method(method, HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> sendFromTerminal(String body) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create("http://localhost:" + service.port() + "/v1/clockings"))
                .header("Terminal-Key", KEY).POST(HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> get(String path) throws Exception {
        return send("GET", path, "");
    }

    private static void assertError(int status, String message, HttpResponse<String> response) {
        assertEquals(status, response.statusCode());
        assertEquals("{\"error\":\"" + message + "\"}", response.body());
    }

    private static String entryOf(String employee) {
        String time = LocalDateTime.now().minusHours(1).truncatedTo(ChronoUnit.SECONDS).toString();
        return "{\"employee\":\"" + employee + "\",\"time\":\"" + time + "\",\"type\":\"IN\",\"origin\":\"TERMINAL\"}";
    }

    @Test
    void registeredClockingAnswers201() throws Exception {
        assertEquals(201, sendFromTerminal(entryOf("E-001")).statusCode());
    }

    @Test
    void clockingWithTheTimeOfTheServerAnswers201() throws Exception {
        assertEquals(201, send("POST", "/v2/clockings", "{\"employee\":\"E-001\",\"type\":\"IN\",\"origin\":\"WEB\"}").statusCode());
    }

    @Test
    void clockingWithItsOwnTimeWithoutTerminalKeyAnswers401() throws Exception {
        assertError(401, "Missing or invalid terminal key", send("POST", "/v1/clockings", entryOf("E-001")));
    }

    @Test
    void monthlyClockingsAreDownloadedAsCsv() throws Exception {
        HttpResponse<String> response = get("/v1/employees/E-001/clockings/months/2026-01");
        assertEquals(200, response.statusCode());
        assertEquals("text/csv; charset=utf-8", response.headers().firstValue("Content-Type").orElseThrow());
        assertEquals("attachment; filename=\"clockings-E-001-2026-01.csv\"",
                response.headers().firstValue("Content-Disposition").orElseThrow());
        assertEquals("id,employee,time,type,origin,previous,seal\r\n", response.body());
    }

    @Test
    void clockingChainAnswersWhetherItIsIntact() throws Exception {
        sendFromTerminal(entryOf("E-001"));
        HttpResponse<String> response = get("/v1/employees/E-001/clockings/chain");
        assertEquals(200, response.statusCode());
        assertTrue(response.body().matches("\\{\"clockings\":1,\"intact\":true,\"head\":\"[0-9a-f]{64}\"}"));
    }

    @Test
    void invalidDataAnswers400() throws Exception {
        assertError(400, "Invalid JSON", sendFromTerminal("{"));
        assertError(400, "Only terminals can send the clocking time", sendFromTerminal(entryOf("E-001").replace("TERMINAL", "WEB")));
        assertError(400, "Missing type", send("POST", "/v2/clockings", "{\"employee\":\"E-001\",\"origin\":\"WEB\"}"));
        assertError(400, "Terminals must send their clockings with their own time and key",
                send("POST", "/v2/clockings", "{\"employee\":\"E-001\",\"type\":\"IN\",\"origin\":\"TERMINAL\"}"));
        assertError(400, "Invalid month: 2026-13", get("/v1/employees/E-001/clockings/months/2026-13"));
    }

    @Test
    void unknownEmployeeAnswers404() throws Exception {
        assertError(404, "Employee not found: E-999", get("/v1/employees/E-999/clockings" + PERIOD));
        assertError(404, "Employee not found: E-999", get("/v1/employees/E-999/clockings/months/2026-01"));
        assertError(404, "Employee not found: E-999", get("/v1/employees/E-999/clockings/chain"));
    }

    @Test
    void conflictsAnswer409() throws Exception {
        sendFromTerminal(entryOf("E-001"));
        assertEquals(409, sendFromTerminal(entryOf("E-001")).statusCode());
        assertEquals(409, sendFromTerminal(entryOf("E-OLD")).statusCode());
    }

    @Test
    void invalidAnswerFromAnotherServiceAnswers502() throws Exception {
        assertError(502, "Employee service answered invalid data", get("/v1/employees/E-BAD/clockings" + PERIOD));
    }

    @Test
    void unavailableServiceAnswers503() throws Exception {
        assertError(503, "Employee service unavailable", get("/v1/employees/E-DOWN/clockings" + PERIOD));
    }

    @Test
    void unexpectedErrorAnswers500() throws Exception {
        assertError(500, "Internal server error", get("/v1/clockings"));
    }

    @Test
    void unknownRouteAnswers404AsJson() throws Exception {
        assertError(404, "Endpoint GET /v1/unknown not found", get("/v1/unknown"));
    }

    @Test
    void healthAnswersOk() throws Exception {
        HttpResponse<String> response = get("/health");
        assertEquals(200, response.statusCode());
        assertEquals("OK", response.body());
    }
}
