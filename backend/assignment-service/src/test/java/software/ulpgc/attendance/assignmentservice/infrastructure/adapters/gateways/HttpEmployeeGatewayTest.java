package software.ulpgc.attendance.assignmentservice.infrastructure.adapters.gateways;

import io.javalin.Javalin;
import io.javalin.http.Context;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.UncheckedIOException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HttpEmployeeGatewayTest {
    private final Javalin employeeService =
            Javalin.create(config -> config.routes.get("/employees/{code}", HttpEmployeeGatewayTest::answer)).start(0);
    private final HttpEmployeeGateway gateway = new HttpEmployeeGateway("http://localhost:" + employeeService.port());

    private static void answer(Context context) {
        switch (context.pathParam("code")) {
            case "E-001" -> context.result("{\"code\":\"E-001\",\"department\":\"Kitchen\"}");
            case "broken" -> context.status(500).result("{\"error\":\"Boom\"}");
            default -> context.status(404).result("{\"error\":\"Employee not found\"}");
        }
    }

    @AfterEach
    void stopEmployeeService() {
        employeeService.stop();
    }

    @Test
    void knownEmployeeReturnsItsDepartment() {
        assertEquals(Optional.of("Kitchen"), gateway.departmentOf("E-001"));
    }

    @Test
    void unknownEmployeeReturnsNothing() {
        assertEquals(Optional.empty(), gateway.departmentOf("E-999"));
    }

    @Test
    void unexpectedAnswerIsReportedAsUnavailable() {
        assertThrows(UncheckedIOException.class, () -> gateway.departmentOf("broken"));
    }

    @Test
    void unavailableEmployeeServiceIsReported() {
        assertThrows(UncheckedIOException.class, () -> new HttpEmployeeGateway("http://localhost:1").departmentOf("E-001"));
    }
}
