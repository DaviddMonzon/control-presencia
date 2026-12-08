package software.ulpgc.attendance.employeeservice.infrastructure.adapters.dtos;

import software.ulpgc.attendance.employeeservice.architecture.model.Employee;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Optional;

import static software.ulpgc.attendance.employeeservice.infrastructure.adapters.dtos.Fields.required;

public record EmployeeDto(String code, String firstName, String lastName, String department, String hiredOn, String leftOn) {
    public static EmployeeDto from(Employee employee) {
        return new EmployeeDto(employee.code(), employee.firstName(), employee.lastName(), employee.department(),
                employee.hiredOn().toString(), employee.leftOn().map(LocalDate::toString).orElse(null));
    }

    public Employee toEmployee() {
        return new Employee(required(code, "code"), required(firstName, "firstName"), required(lastName, "lastName"),
                required(department, "department"), dateOf(required(hiredOn, "hiredOn"), "hiredOn"),
                Optional.ofNullable(leftOn).filter(date -> !date.isBlank()).map(date -> dateOf(date, "leftOn")));
    }

    public static LocalDate dateOf(String value, String field) {
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid " + field + ": " + value);
        }
    }
}
