package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import java.util.List;
import java.util.Map;

public record EmployeesPage(int total, String text, List<Choice> departments, List<Choice> situations, String count, List<EmployeeRow> rows, Pager pager, String newLink, String cancelLink,
                            EmployeePanel panel, EmployeeForm form, List<Choice> formDepartments, boolean addsDepartment, Map<String, String> errors) {
}
