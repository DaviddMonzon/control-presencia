package software.ulpgc.attendance.presenceservice.infrastructure.adapters.gateways;

import io.javalin.Javalin;
import io.javalin.http.Context;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.presenceservice.architecture.model.Employment;

import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class HttpEmployeeGatewayTest {
    private static final LocalDate HIRED = LocalDate.of(2025, 1, 1);
    private final Javalin employeeService = Javalin.create(config -> {
        config.routes.get("/v1/employees", context -> context.result("[{\"code\":\"E-001\",\"hiredOn\":\"2025-01-01\"},{\"code\":\"E-003\",\"hiredOn\":\"2025-01-01\"}]"));
        config.routes.get("/v1/employees/{code}", HttpEmployeeGatewayTest::answer);
    }).start(0);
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
        assertEquals(Optional.of(new Employment(HIRED, Optional.empty())), gateway.employmentOf("E-001"));
    }

    @Test
    void readsTheLeavingDateOfAFormerEmployee() {
        assertEquals(Optional.of(new Employment(HIRED, Optional.of(LocalDate.of(2025, 12, 31)))), gateway.employmentOf("E-003"));
    }

    @Test
    void unknownEmployeeHasNoEmployment() {
        assertEquals(Optional.empty(), gateway.employmentOf("E-999"));
    }

    @Test
    void readsTheCodesOfAllEmployees() {
        assertEquals(List.of("E-001", "E-003"), gateway.codes());
    }

    @Test
    void unavailableEmployeeServiceIsReported() {
        assertThrows(UncheckedIOException.class, () -> new HttpEmployeeGateway("http://localhost:1").codes());
    }

    @Test
    void employeeWithoutHireDateIsReportedAsInvalid() {
        assertThrows(InvalidResponseException.class, () -> gateway.employmentOf("E-BAD"));
    }
}
