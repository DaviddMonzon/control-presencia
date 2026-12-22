package software.ulpgc.attendance.clockingapp.infrastructure;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.clockingapp.architecture.model.Employee;
import software.ulpgc.attendance.clockingapp.architecture.ports.EmployeeGateway;
import software.ulpgc.attendance.clockingapp.architecture.ports.UnreachableBackendException;
import software.ulpgc.attendance.clockingapp.architecture.usecases.FakeBackend;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {
    private final FakeBackend backend = new FakeBackend();
    private boolean isUnreachable = false;
    private final EmployeeGateway employees = code -> {
        if (isUnreachable) throw new UnreachableBackendException("Down", null);
        return backend.find(code);
    };
    private final Javalin app = Javalin.create(config -> Main.init(config, employees, backend, backend, backend, Clock.systemDefaultZone())).start(0);
    private final HttpClient client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build();

    @AfterEach
    void stopApp() {
        app.stop();
    }

    private HttpResponse<String> send(HttpRequest.Builder request) throws Exception {
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpRequest.Builder to(String path) {
        return HttpRequest.newBuilder(URI.create("http://localhost:" + app.port() + path));
    }

    private HttpResponse<String> get(String path) throws Exception {
        return send(to(path));
    }

    private HttpResponse<String> clock(String code, String type) throws Exception {
        return send(to("/clockings").header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString("code=" + code + "&type=" + type)));
    }

    private static void assertShows(int status, String text, HttpResponse<String> response) {
        assertEquals(status, response.statusCode());
        assertTrue(response.body().contains(text), response.body());
    }

    @Test
    void homeAsksForTheCode() throws Exception {
        assertShows(200, "Tu código", get("/"));
    }

    @Test
    void knownEmployeeCanRegisterTheEntry() throws Exception {
        assertShows(200, "Registrar entrada", get("/workday?code=0101"));
    }

    @Test
    void registeredEntryIsConfirmedAndThenOffersTheExit() throws Exception {
        assertShows(200, "Entrada registrada a las", clock("0101", "IN"));
        assertShows(200, "Registrar salida", get("/workday?code=0101"));
    }

    @Test
    void entryRegisteredInAnotherTerminalIsExplained() throws Exception {
        clock("0101", "IN");
        assertShows(409, "Tu entrada ya estaba registrada a las", clock("0101", "IN"));
    }

    @Test
    void unknownCodeIsExplained() throws Exception {
        assertShows(404, "No hay nadie con el código 0499.", get("/workday?code=0499"));
    }

    @Test
    void typedCodeIsEscaped() throws Exception {
        assertFalse(get("/workday?code=%3Cscript%3E").body().contains("<script>alert"));
        assertShows(404, "&lt;script&gt;", get("/workday?code=%3Cscript%3E"));
    }

    @Test
    void formerEmployeeIsNotRevealed() throws Exception {
        backend.employee = new Employee("0101", "Ana Suárez", "Oficina", LocalDate.of(2025, 2, 3), Optional.of(LocalDate.of(2025, 3, 1)));
        assertShows(409, "Este código no puede fichar. Habla con tu responsable.", get("/workday?code=0101"));
    }

    @Test
    void unreachableBackendIsExplained() throws Exception {
        isUnreachable = true;
        assertShows(503, "Sin conexión con el servidor. Reintentando…", get("/workday?code=0101"));
    }

    @Test
    void emptyCodeGoesBackHome() throws Exception {
        assertShows(200, "Tu código", get("/workday?code="));
        assertShows(200, "Tu código", get("/confirmation?code=0101"));
    }

    @Test
    void unknownPagesLeadToTheHomePage() throws Exception {
        assertEquals("/", get("/nothing").uri().getPath());
        assertEquals("/", get("/confirmation").uri().getPath());
    }

    @Test
    void servesTheStyleAndTheHealth() throws Exception {
        assertEquals(200, get("/kiosk.css").statusCode());
        assertEquals(200, get("/icon.svg").statusCode());
        assertShows(200, "OK", get("/health"));
    }
}
