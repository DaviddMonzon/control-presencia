package software.ulpgc.attendance.clockingapp.infrastructure.adapters.gateways;

import io.javalin.Javalin;
import io.javalin.http.Context;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.clockingapp.architecture.model.Employee;
import software.ulpgc.attendance.clockingapp.architecture.ports.BackendException;

import java.time.Duration;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HttpEmployeeGatewayTest {
    private final Javalin service = Javalin.create(config -> config.routes.get("/v1/employees/{code}", HttpEmployeeGatewayTest::answer)).start(0);
    private final HttpEmployeeGateway gateway = new HttpEmployeeGateway(new ServiceClient("http://localhost:" + service.port(), Duration.ofSeconds(5)));

    private static void answer(Context context) {
        switch (context.pathParam("code")) {
            case "0101" -> context.result("{\"code\":\"0101\",\"firstName\":\"Ana\",\"lastName\":\"Suárez\",\"department\":\"Oficina\",\"hiredOn\":\"2025-02-03\"}");
            case "bad" -> context.result("{\"code\":\"bad\"}");
            default -> context.status(404).result("{\"error\":\"Employee not found\"}");
        }
    }

    @AfterEach
    void stopService() {
        service.stop();
    }

    @Test
    void readsAnEmployee() {
        assertEquals(Optional.of(new Employee("0101", "Ana Suárez", "Oficina", LocalDate.of(2025, 2, 3), Optional.empty())), gateway.find("0101"));
    }

    @Test
    void unknownEmployeeIsEmpty() {
        assertEquals(Optional.empty(), gateway.find("0499"));
    }

    @Test
    void employeeWithoutHireDateIsReported() {
        assertThrows(BackendException.class, () -> gateway.find("bad"));
    }
}
