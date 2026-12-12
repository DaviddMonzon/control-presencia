package software.ulpgc.attendance.clockingservice.infrastructure.adapters.gateways;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.UncheckedIOException;

import static org.junit.jupiter.api.Assertions.*;

class HttpEmployeeGatewayTest {
    private final Javalin employeeService = Javalin.create(config -> config.routes.get("/employees/{code}", context -> {
        if (context.pathParam("code").equals("E-001")) context.result("{\"code\":\"E-001\"}");
        else context.status(404).result("{\"error\":\"Employee not found\"}");
    })).start(0);
    private final HttpEmployeeGateway gateway = new HttpEmployeeGateway("http://localhost:" + employeeService.port());

    @AfterEach
    void stopEmployeeService() {
        employeeService.stop();
    }

    @Test
    void knownEmployeeExists() {
        assertTrue(gateway.exists("E-001"));
    }

    @Test
    void unknownEmployeeDoesNotExist() {
        assertFalse(gateway.exists("E-999"));
    }

    @Test
    void unavailableEmployeeServiceIsReported() {
        assertThrows(UncheckedIOException.class, () -> new HttpEmployeeGateway("http://localhost:1").exists("E-001"));
    }
}
