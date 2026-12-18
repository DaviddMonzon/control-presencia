package software.ulpgc.attendance.presenceservice.architecture.model;

public record Alert(String employee, Incident incident) {
    public Alert {
        if (employee == null || employee.isBlank()) throw new IllegalArgumentException("Missing employee code");
        if (incident == null) throw new IllegalArgumentException("Missing incident");
        employee = employee.strip();
    }
}
