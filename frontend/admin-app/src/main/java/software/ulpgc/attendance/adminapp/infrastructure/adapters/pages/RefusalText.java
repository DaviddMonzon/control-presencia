package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.adminapp.architecture.model.Employee;
import software.ulpgc.attendance.adminapp.architecture.ports.Refusal;

import java.util.List;
import java.util.Optional;

public class RefusalText {
    private final List<Employee> employees;

    public RefusalText(List<Employee> employees) {
        this.employees = employees;
    }

    public String of(Refusal refusal, String written) {
        return switch (refusal) {
            case SCHEDULE_NAME_TAKEN -> "Ya hay un horario que se llama «" + written + "». Elige otro nombre.";
            case SCHEDULE_NOT_FOUND -> "Ese horario ya no existe. Recarga la lista.";
            case HOLIDAY_REPEATED -> "Ese día ya es festivo en este horario.";
            case EMPLOYEE_CODE_TAKEN -> "Ese código ya es de " + nameOf(written) + ".";
            case EMPLOYEE_NOT_FOUND -> "No se encuentra a «" + written + "». Elige una persona de la lista.";
            case EMPLOYEE_NOT_ACTIVE -> leavingOf(written).map(date -> nameOf(written) + " está de baja desde el " + date + ".").orElse(nameOf(written) + " no está de alta en esa fecha.");
            case EMPLOYEE_ALREADY_LEFT -> nameOf(written) + " ya está de baja" + leavingOf(written).map(date -> " desde el " + date).orElse("") + ".";
            case DEPARTMENT_NOT_FOUND -> "No hay nadie en el departamento «" + written + "». Revisa el nombre.";
        };
    }

    private String nameOf(String code) {
        return found(code).map(Employee::name).orElse("otra persona");
    }

    private Optional<String> leavingOf(String code) {
        return found(code).flatMap(Employee::leftOn).map(SpanishText::date);
    }

    private Optional<Employee> found(String code) {
        return employees.stream().filter(employee -> employee.code().equalsIgnoreCase(code)).findFirst();
    }
}
