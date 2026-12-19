package software.ulpgc.attendance.assignmentservice.infrastructure;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.assignmentservice.architecture.model.Assignment;
import software.ulpgc.attendance.assignmentservice.architecture.model.Department;
import software.ulpgc.attendance.assignmentservice.architecture.model.Employment;
import software.ulpgc.attendance.assignmentservice.architecture.ports.EmployeeGateway;
import software.ulpgc.attendance.assignmentservice.infrastructure.adapters.gateways.InvalidResponseException;
import software.ulpgc.attendance.assignmentservice.infrastructure.adapters.persistence.InMemoryAssignmentStore;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MainTest {
    private static final EmployeeGateway EMPLOYEES = new EmployeeGateway() {
        @Override
        public Optional<Employment> employmentOf(String code) {
            return switch (code) {
                case "E-001" -> Optional.of(new Employment("E-001", "Kitchen", LocalDate.of(2020, 1, 1), Optional.empty()));
                case "E-OLD" -> Optional.of(new Employment("E-OLD", "Kitchen", LocalDate.of(2020, 1, 1), Optional.of(LocalDate.of(2020, 12, 31))));
                case "E-BAD" -> throw new InvalidResponseException("Employee", new IllegalArgumentException());
                case "E-DOWN" -> throw new UncheckedIOException("Employee service unavailable", new IOException());
                default -> Optional.empty();
            };
        }

        @Override
        public Optional<Department> departmentNamed(String name) {
            return Optional.of(name).filter("Kitchen"::equals).map(Department::new);
        }
    };
    private final InMemoryAssignmentStore store = new InMemoryAssignmentStore() {
        @Override
        public Map<String, Assignment> all() {
            throw new RuntimeException("Broken store");
        }
    };
    private final Javalin service = Javalin.create(config -> Main.init(config, store, EMPLOYEES, "office"::equals)).start(0);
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
    void assignedScheduleAnswers201() throws Exception {
        assertEquals(201, send("POST", "/v1/assignments", "{\"employee\":\"E-001\",\"scheduleId\":\"office\",\"start\":\"2026-01-01\"}").statusCode());
    }

    @Test
    void invalidDataAnswers400() throws Exception {
        assertError(400, "Invalid JSON", send("POST", "/v1/assignments", "{"));
    }

    @Test
    void missingReferencesAnswer404() throws Exception {
        assertError(404, "Employee not found: E-999", get("/v1/employees/E-999/assignments"));
        assertEquals(404, get("/v1/assignments/unknown").statusCode());
        assertEquals(404, send("POST", "/v1/assignments", "{\"employee\":\"E-001\",\"scheduleId\":\"night\",\"start\":\"2026-01-01\"}").statusCode());
        assertError(404, "Department not found: Kitchn", send("POST", "/v1/assignments", "{\"department\":\"Kitchn\",\"scheduleId\":\"office\",\"start\":\"2026-01-01\"}"));
    }

    @Test
    void formerEmployeeAnswers409() throws Exception {
        assertError(409, "Employee not active on 2026-01-01: E-OLD",
                send("POST", "/v1/assignments", "{\"employee\":\"E-OLD\",\"scheduleId\":\"office\",\"start\":\"2026-01-01\"}"));
    }

    @Test
    void invalidAnswerFromAnotherServiceAnswers502() throws Exception {
        assertError(502, "Employee service answered invalid data", get("/v1/employees/E-BAD/assignments"));
    }

    @Test
    void unavailableServiceAnswers503() throws Exception {
        assertError(503, "Employee service unavailable", get("/v1/employees/E-DOWN/assignments"));
    }

    @Test
    void unexpectedErrorAnswers500() throws Exception {
        assertError(500, "Internal server error", get("/v1/assignments"));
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
