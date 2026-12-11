package software.ulpgc.attendance.assignmentservice.architecture.model;

public record Department(String name) implements Assignee {
    public Department {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Missing department name");
        name = name.strip();
    }
}
