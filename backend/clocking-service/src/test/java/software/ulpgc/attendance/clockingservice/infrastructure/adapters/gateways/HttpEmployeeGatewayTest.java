package software.ulpgc.attendance.clockingservice.infrastructure.adapters.gateways;

import io.javalin.Javalin;
import io.javalin.http.Context;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.clockingservice.architecture.model.Employment;

import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class HttpEmployeeGatewayTest {
    private static final LocalDate HIRED = LocalDate.of(2025, 1, 1);
    private final Javalin employeeService =
            Javalin.create(config -> config.routes.get("/v1/employees/{code}", HttpEmployeeGatewayTest::answer)).start(0);
    private final HttpEmployeeGateway gateway = new HttpEmployeeGateway("http://localhost:" + employeeService.port());

    private static void answer(Context context) {
        switch (context.pathParam("code")) {
            case "E-001" -> context.result("{\"code\":\"E-001\",\"hiredOn\":\"2025-01-01\"}");
            case "E-003" -> context.result("{\"code\":\"E-003\",\"hiredOn\":\"2025-01-01\",\"leftOn\":\"2025-12-31\"}");
            case "E-BAD" -> context.result("{\"code\":\"E-BAD\"}");
            default -> context.status(404).result("{\"error\":\"Employee not found\"}");
        }
    }

    @AfterEach
    void stopEmployeeService() {
        employeeService.stop();
    }

    @Test
    void readsTheEmploymentOfACurrentEmployee() {
        assertEquals(Optional.of(new Employment("E-001", HIRED, Optional.empty())), gateway.employmentOf("E-001"));
    }

    @Test
    void readsTheLeavingDateOfAFormerEmployee() {
        assertEquals(Optional.of(new Employment("E-003", HIRED, Optional.of(LocalDate.of(2025, 12, 31)))), gateway.employmentOf("E-003"));
    }

    @Test
    void unknownEmployeeHasNoEmployment() {
        assertEquals(Optional.empty(), gateway.employmentOf("E-999"));
    }

    @Test
    void unavailableEmployeeServiceIsReported() {
        assertThrows(UncheckedIOException.class, () -> new HttpEmployeeGateway("http://localhost:1").employmentOf("E-001"));
    }

    @Test
    void employeeWithoutHireDateIsReportedAsInvalid() {
        assertThrows(InvalidResponseException.class, () -> gateway.employmentOf("E-BAD"));
    }
}
