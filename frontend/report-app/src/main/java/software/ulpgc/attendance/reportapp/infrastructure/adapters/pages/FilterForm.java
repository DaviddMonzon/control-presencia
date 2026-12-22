package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.reportapp.architecture.model.Employee;
import software.ulpgc.attendance.reportapp.architecture.model.EmployeeFilter;

import java.util.List;

public record FilterForm(String text, List<Choice> departments) {
    public static FilterForm of(EmployeeFilter filter, List<Employee> employees) {
        return new FilterForm(filter.text(), Choice.of(employees.stream().map(Employee::department).distinct().sorted().toList(), filter.department()));
    }

    public static EmployeeFilter filterOf(Query query) {
        return new EmployeeFilter(query.get("text"), query.get("department"));
    }
}
