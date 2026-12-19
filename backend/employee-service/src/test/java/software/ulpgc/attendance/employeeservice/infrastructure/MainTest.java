package software.ulpgc.attendance.employeeservice.infrastructure;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.employeeservice.architecture.model.Employee;
import software.ulpgc.attendance.employeeservice.infrastructure.adapters.persistence.InMemoryEmployeeStore;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MainTest {
    private static final String ANA = "{\"code\":\"E-001\",\"firstName\":\"Ana\",\"lastName\":\"Pérez\",\"department\":\"Kitchen\",\"hiredOn\":\"2025-01-01\"}";
    private final InMemoryEmployeeStore store = new InMemoryEmployeeStore() {
        @Override
        public Optional<Employee> load(String code) {
            if (code.equals("BOOM")) throw new RuntimeException("Broken store");
            return super.load(code);
        }
    };
    private final Javalin service = Javalin.create(config -> Main.init(config, store)).start(0);
    private final HttpClient client = HttpClient.newHttpClient();

    @AfterEach
    void stopService() {
        service.stop();
    }

    private HttpResponse<String> send(String method, String path, String body) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create("http://localhost:" + service.port() + path))
                .method(method, HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> get(String path) throws Exception {
        return send("GET", path, "");
    }

    private static void assertError(int status, String message, HttpResponse<String> response) {
        assertEquals(status, response.statusCode());
        assertEquals("{\"error\":\"" + message + "\"}", response.body());
    }

    @Test
    void createdEmployeeAnswers201() throws Exception {
        assertEquals(201, send("POST", "/v1/employees", ANA).statusCode());
    }

    @Test
    void invalidDataAnswers400() throws Exception {
        assertError(400, "Invalid JSON", send("POST", "/v1/employees", "{"));
        assertError(400, "Missing firstName", send("POST", "/v1/employees", "{\"code\":\"E-001\"}"));
    }

    @Test
    void unknownEmployeeAnswers404() throws Exception {
        assertError(404, "Employee not found: E-999", get("/v1/employees/E-999"));
    }

    @Test
    void conflictsAnswer409() throws Exception {
        send("POST", "/v1/employees", ANA);
        assertEquals(409, send("POST", "/v1/employees", ANA).statusCode());
        send("POST", "/v1/employees/E-001/termination", "{\"date\":\"2026-01-31\"}");
        assertEquals(409, send("POST", "/v1/employees/E-001/termination", "{\"date\":\"2026-01-31\"}").statusCode());
    }

    @Test
    void unexpectedErrorAnswers500() throws Exception {
        assertError(500, "Internal server error", get("/v1/employees/BOOM"));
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
