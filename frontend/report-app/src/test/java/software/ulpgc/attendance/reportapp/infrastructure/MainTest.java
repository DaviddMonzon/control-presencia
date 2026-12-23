package software.ulpgc.attendance.reportapp.infrastructure;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.reportapp.architecture.model.Alert;
import software.ulpgc.attendance.reportapp.architecture.model.Clocking;
import software.ulpgc.attendance.reportapp.architecture.model.ClockingChain;
import software.ulpgc.attendance.reportapp.architecture.model.Incident;
import software.ulpgc.attendance.reportapp.architecture.model.IncidentType;
import software.ulpgc.attendance.reportapp.architecture.model.PresenceStatus;
import software.ulpgc.attendance.reportapp.architecture.usecases.FakeBackend;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 18);
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-18T19:45:00Z"), ZoneId.of("UTC"));
    private final FakeBackend backend = new FakeBackend();
    private final Javalin app = Javalin.create(config -> Main.init(config, backend, backend, backend.alertGateway(), backend, backend, CLOCK)).start(0);
    private final HttpClient client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build();

    @AfterEach
    void stopApp() {
        app.stop();
    }

    private HttpRequest.Builder to(String path) {
        return HttpRequest.newBuilder(URI.create("http://localhost:" + app.port() + path));
    }

    private HttpResponse<String> send(HttpRequest.Builder request) throws Exception {
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private String page(String path) throws Exception {
        HttpResponse<String> response = send(to(path));
        assertEquals(200, response.statusCode(), response.body());
        return response.body();
    }

    private static void assertShows(String text, String page) {
        assertTrue(page.contains(text), page);
    }

    @Test
    void dayShowsWhoIsMissingAndTheAlerts() throws Exception {
        backend.presences.put("0101", FakeBackend.presence(TODAY, PresenceStatus.ABSENT, 7, 0));
        backend.alerts.add(new Alert("a", "0201", new Incident(IncidentType.OVERTIME, TODAY.atTime(18, 0))));
        String page = page("/");
        assertShows("Viernes 18 <span>diciembre 2026</span>", page);
        assertShows("Ana Suárez", page);
        assertShows("Horas extra · 18:00", page);
    }

    @Test
    void dayFiltersByStatus() throws Exception {
        backend.presences.put("0101", FakeBackend.presence(TODAY, PresenceStatus.PRESENT, 7, 7));
        assertFalse(page("/day?status=ABSENT").contains("Ana Suárez"));
    }

    @Test
    void futureDayIsExplained() throws Exception {
        assertShows("Ese día aún no ha llegado.", page("/day?date=2027-01-01"));
    }

    @Test
    void brokerDownOnlyAffectsTheAlerts() throws Exception {
        backend.isBrokerDown = true;
        assertShows("Las alertas no están disponibles ahora.", page("/day"));
    }

    @Test
    void dismissedAlertDisappears() throws Exception {
        backend.alerts.add(new Alert("a", "0101", new Incident(IncidentType.LATE_ARRIVAL, TODAY.atTime(8, 14))));
        HttpResponse<String> response = send(to("/alerts/dismissal").header("Content-Type", "application/x-www-form-urlencoded").POST(HttpRequest.BodyPublishers.ofString("id=a")));
        assertEquals(200, response.statusCode());
        assertEquals(List.of(), backend.alerts);
    }

    @Test
    void reportShowsTheDaysAndTheClockings() throws Exception {
        backend.presences.put("0101", FakeBackend.presence(TODAY, PresenceStatus.PRESENT, 7, 7));
        backend.clockings.add(new Clocking(TODAY.atTime(8, 9), true, "TERMINAL"));
        String page = page("/report?employee=0101");
        assertShows("Ana Suárez <span>0101</span>", page);
        assertShows("Vie 18", page);
        assertShows("08:09", page);
    }

    @Test
    void incidentAfterMidnightOpensTheDayTheShiftStarted() throws Exception {
        Incident departure = new Incident(IncidentType.EARLY_DEPARTURE, TODAY.atTime(5, 20));
        backend.presences.put("0101", FakeBackend.presence(TODAY.minusDays(1), PresenceStatus.INCIDENT, 8, 6, departure));
        backend.clockings.add(new Clocking(TODAY.minusDays(1).atTime(22, 58), true, "TERMINAL"));
        assertShows("22:58", page("/report?employee=0101&day=2026-12-18T05:20"));
    }

    @Test
    void unknownEmployeeAndWrongDatesAreExplained() throws Exception {
        assertShows("No se encuentra a «0499». Elige una persona de la lista.", page("/report?employee=0499"));
        assertShows("La fecha final es anterior a la inicial.", page("/report?employee=0101&from=2026-12-10&to=2026-12-01"));
    }

    @Test
    void incidentsAreListedByType() throws Exception {
        backend.incidents.put("0101", List.of(new Incident(IncidentType.ABSENCE, TODAY.atTime(8, 0))));
        assertShows("vie 18, 08:00", page("/incidents"));
        assertShows("Sin incidencias entre esas fechas.", page("/incidents?type=OVERTIME"));
    }

    @Test
    void recordsAreCheckedOnDemand() throws Exception {
        backend.chains.put("0101", new ClockingChain(2, true, "a4e2ffffffff19f0", Optional.empty()));
        assertShows("Todavía no se ha comprobado ninguna cadena.", page("/records"));
        String checked = page("/records?check=all");
        assertShows("✓ Íntegra", checked);
        assertShows("No se ha podido comprobar.", checked);
    }

    @Test
    void csvIsDownloadedFromTheBackend() throws Exception {
        HttpResponse<String> response = send(to("/records/0101/2026-12.csv"));
        assertEquals("id,employee\r\n2026-12,0101\r\n", response.body());
        assertEquals("attachment; filename=\"fichajes-0101-2026-12.csv\"", response.headers().firstValue("Content-Disposition").orElseThrow());
        assertEquals(400, send(to("/records/0101/diciembre.csv")).statusCode());
    }

    @Test
    void unknownPagesAreExplained() throws Exception {
        HttpResponse<String> response = send(to("/nothing"));
        assertEquals(404, response.statusCode());
        assertShows("Esta página no existe", response.body());
    }

    @Test
    void servesTheStyleAndTheHealth() throws Exception {
        assertShows("Schibsted", page("/app.css"));
        assertEquals("OK", page("/health"));
    }
}
