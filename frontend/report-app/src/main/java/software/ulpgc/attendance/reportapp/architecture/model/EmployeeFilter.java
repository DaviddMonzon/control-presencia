package software.ulpgc.attendance.reportapp.architecture.model;

import java.text.Normalizer;
import java.util.Locale;

public record EmployeeFilter(String text, String department) {
    public static String simplified(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }

    public boolean accepts(Employee employee) {
        return (department.isEmpty() || department.equals(employee.department()))
                && simplified(employee.code() + " " + employee.name() + " " + employee.code()).contains(simplified(text));
    }
}
