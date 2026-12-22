package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.adminapp.architecture.model.Employee;

import java.time.LocalDate;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public record EmployeeForm(String code, String firstName, String lastName, String department, String newDepartment, String hiredOn) {
    public static final String NEW_DEPARTMENT = "+";
    private static final String CODE = "[A-Za-z0-9](?:[A-Za-z0-9-]{0,18}[A-Za-z0-9])?";

    public static EmployeeForm empty(LocalDate today) {
        return new EmployeeForm("", "", "", "", "", today.toString());
    }

    public static EmployeeForm of(Form form) {
        return new EmployeeForm(form.get("code").toUpperCase(Locale.ROOT), form.get("firstName"), form.get("lastName"), form.get("department"), form.get("newDepartment"), form.get("hiredOn"));
    }

    public Map<String, String> validate() {
        return new Errors().check(!code.isEmpty(), "code", "Falta el código.")
                .check(code.matches(CODE), "code", "El código solo puede llevar letras, cifras y guiones (hasta 20).")
                .check(!firstName.isEmpty(), "firstName", "Falta el nombre.")
                .check(!lastName.isEmpty(), "lastName", "Faltan los apellidos.")
                .check(!chosenDepartment().isEmpty(), "department", "Falta el departamento.")
                .checkDate(hiredOn, "hiredOn", "Falta la fecha de alta.").all();
    }

    public Employee toEmployee() {
        return new Employee(code, firstName, lastName, chosenDepartment(), LocalDate.parse(hiredOn), Optional.empty());
    }

    private String chosenDepartment() {
        return department.equals(NEW_DEPARTMENT) ? newDepartment : department;
    }
}
