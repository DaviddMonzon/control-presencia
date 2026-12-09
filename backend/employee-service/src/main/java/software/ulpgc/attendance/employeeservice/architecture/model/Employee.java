package software.ulpgc.attendance.employeeservice.architecture.model;

import java.time.LocalDate;
import java.util.Optional;

public record Employee(String code, String firstName, String lastName, String department,
                       LocalDate hiredOn, Optional<LocalDate> leftOn) {
    private static final String CODE_PATTERN = "[A-Za-z0-9](?:[A-Za-z0-9-]{0,18}[A-Za-z0-9])?";

    public Employee {
        if (code == null || !code.matches(CODE_PATTERN)) throw new IllegalArgumentException("Invalid code: " + code);
        if (firstName == null || firstName.isBlank()) throw new IllegalArgumentException("Missing first name");
        if (lastName == null || lastName.isBlank()) throw new IllegalArgumentException("Missing last name");
        if (department == null || department.isBlank()) throw new IllegalArgumentException("Missing department");
        if (hiredOn == null) throw new IllegalArgumentException("Missing hire date");
        if (leftOn == null) throw new IllegalArgumentException("Missing leaving date");
        if (leftOn.filter(date -> date.isBefore(hiredOn)).isPresent())
            throw new IllegalArgumentException("Leaving date before hire date: " + leftOn.get());
        firstName = firstName.strip();
        lastName = lastName.strip();
        department = department.strip();
    }

    public Employee terminatedOn(LocalDate date) {
        if (date == null) throw new IllegalArgumentException("Missing leaving date");
        if (leftOn.isPresent()) throw new EmploymentAlreadyTerminatedException(code);
        return new Employee(code, firstName, lastName, department, hiredOn, Optional.of(date));
    }
}
