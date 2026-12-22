package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.adminapp.architecture.model.Employee;

import java.util.List;

public class Departments {
    public static List<Choice> of(List<Employee> employees, String selected) {
        return Choice.of(employees.stream().map(Employee::department).distinct().sorted().toList(), selected);
    }
}
