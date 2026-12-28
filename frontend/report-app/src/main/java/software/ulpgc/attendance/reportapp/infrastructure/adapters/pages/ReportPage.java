package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.reportapp.architecture.model.Clocking;
import software.ulpgc.attendance.reportapp.architecture.model.Employee;
import software.ulpgc.attendance.reportapp.architecture.model.EmployeeFilter;
import software.ulpgc.attendance.reportapp.architecture.model.EmployeeReport;
import software.ulpgc.attendance.reportapp.architecture.model.Period;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

public record ReportPage(PeriodForm period, String employee, List<String> people, String code, String name, String department, String error, String message,
                         ReportSummary summary, List<ReportRow> rows, String day, List<ClockingLine> clockings, String csv) {
    public static ReportPage empty(PeriodForm period, String employee, List<Employee> people, String error) {
        return new ReportPage(period, employee, labelsOf(people), "", "", "", error, "", null, List.of(), "", List.of(), "");
    }

    public static ReportPage of(EmployeeReport found, PeriodForm period, List<Employee> people, LocalDate day, List<Clocking> clockings, Query query) {
        Employee employee = found.employee();
        return new ReportPage(period, labelOf(employee), labelsOf(people), employee.code(), employee.name(), employee.department(), "", messageOf(found, period.period()),
                ReportSummary.of(found.report()), ReportRow.of(found.report().days(), day, query), SpanishText.date(day, "EEE d"),
                clockings.stream().map(ClockingLine::of).toList(), "/records/" + employee.code() + "/" + YearMonth.from(day) + ".csv");
    }

    public static String codeIn(String label, List<Employee> people) {
        String text = label.substring(label.lastIndexOf('·') + 1).strip();
        List<Employee> found = people.stream().filter(new EmployeeFilter(text, "")::accepts).toList();
        boolean isCode = people.stream().anyMatch(employee -> employee.code().equalsIgnoreCase(text));
        return isCode || found.size() != 1 ? text : found.getFirst().code();
    }

    private static List<String> labelsOf(List<Employee> people) {
        return people.stream().map(ReportPage::labelOf).toList();
    }

    private static String labelOf(Employee employee) {
        return employee.name() + " · " + employee.code();
    }

    private static String messageOf(EmployeeReport found, Period period) {
        if (!found.report().days().isEmpty()) return "";
        String name = found.employee().name();
        return found.employee().leftOn().filter(period.from()::isAfter)
                .map(left -> name + " no trabajaba en esas fechas: está de baja desde el " + SpanishText.date(left, "dd/MM/yyyy") + ".")
                .orElse(name + " no tiene horario asignado entre esas fechas. Asígnale uno en Administración.");
    }
}
