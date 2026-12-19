package software.ulpgc.attendance.assignmentservice.infrastructure.adapters.gateways;

import io.javalin.Javalin;
import io.javalin.http.Context;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.assignmentservice.architecture.model.Department;
import software.ulpgc.attendance.assignmentservice.architecture.model.Employment;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HttpEmployeeGatewayTest {
    private static final LocalDate HIRED = LocalDate.of(2025, 1, 1);
    private final Javalin employeeService =
            Javalin.create(config -> {
                config.routes.get("/v1/employees", context -> context.result("[{\"code\":\"E-001\",\"department\":\"Kitchen\"},{\"code\":\"E-003\",\"department\":\"Nursing\"}]"));
                config.routes.get("/v1/employees/{code}", HttpEmployeeGatewayTest::answer);
            }).start(0);
    private final HttpEmployeeGateway gateway = new HttpEmployeeGateway("http://localhost:" + employeeService.port());

    private static void answer(Context context) {
        switch (context.pathParam("code")) {
            case "E-001" -> context.result("{\"code\":\"E-001\",\"department\":\"Kitchen\",\"hiredOn\":\"2025-01-01\"}");
            case "E-003" -> context.result("{\"code\":\"E-003\",\"department\":\"Kitchen\",\"hiredOn\":\"2025-01-01\",\"leftOn\":\"2025-12-31\"}");
            case "E-002" -> context.result("{\"code\":\"E-002\"}");
            default -> context.status(404).result("{\"error\":\"Employee not found\"}");
        }
    }

    @AfterEach
    void stopEmployeeService() {
        employeeService.stop();
    }

    @Test
    void readsTheEmploymentOfACurrentEmployee() {
        assertEquals(Optional.of(new Employment("E-001", "Kitchen", HIRED, Optional.empty())), gateway.employmentOf("E-001"));
    }

    @Test
    void readsTheLeavingDateOfAFormerEmployee() {
        assertEquals(Optional.of(new Employment("E-003", "Kitchen", HIRED, Optional.of(LocalDate.of(2025, 12, 31)))), gateway.employmentOf("E-003"));
    }

    @Test
    void findsADepartmentOfTheEmployeesIgnoringCase() {
        assertEquals(Optional.of(new Department("Nursing")), gateway.departmentNamed(" nursing "));
        assertEquals(Optional.empty(), gateway.departmentNamed("Kitchn"));
    }

    @Test
    void unknownEmployeeReturnsNothing() {
        assertEquals(Optional.empty(), gateway.employmentOf("E-999"));
    }

    @Test
    void employeeWithoutDepartmentOrHireDateIsReportedAsInvalid() {
        assertThrows(InvalidResponseException.class, () -> gateway.employmentOf("E-002"));
    }
}
