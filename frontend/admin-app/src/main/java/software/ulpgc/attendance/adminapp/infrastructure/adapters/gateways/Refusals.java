package software.ulpgc.attendance.adminapp.infrastructure.adapters.gateways;

import software.ulpgc.attendance.adminapp.architecture.ports.BackendException;
import software.ulpgc.attendance.adminapp.architecture.ports.Refusal;
import software.ulpgc.attendance.adminapp.architecture.ports.RefusedException;

import java.util.Map;

public class Refusals {
    private static final Map<String, Refusal> BY_ERROR = Map.of(
            "Schedule already exists", Refusal.SCHEDULE_NAME_TAKEN,
            "Schedule not found", Refusal.SCHEDULE_NOT_FOUND,
            "Holiday already exists", Refusal.HOLIDAY_REPEATED,
            "Employee already exists", Refusal.EMPLOYEE_CODE_TAKEN,
            "Employee not found", Refusal.EMPLOYEE_NOT_FOUND,
            "Employee not active", Refusal.EMPLOYEE_NOT_ACTIVE,
            "Employment already terminated", Refusal.EMPLOYEE_ALREADY_LEFT,
            "Department not found", Refusal.DEPARTMENT_NOT_FOUND);

    public static void translate(Runnable request) {
        try {
            request.run();
        } catch (RequestRejectedException e) {
            throw BY_ERROR.entrySet().stream().filter(entry -> e.isAbout(entry.getKey())).findFirst()
                    .<RuntimeException>map(entry -> new RefusedException(entry.getValue(), e)).orElse(new BackendException("Rejected: " + e.getMessage(), e));
        }
    }
}
