package software.ulpgc.attendance.assignmentservice.architecture.model;

public record Employee(String code) implements Assignee {
    public Employee {
        if (code == null || code.isBlank()) throw new IllegalArgumentException("Missing employee code");
        code = code.strip();
    }

    @Override
    public boolean sameAs(Assignee other) {
        return other instanceof Employee employee && employee.code.equalsIgnoreCase(code);
    }
}
