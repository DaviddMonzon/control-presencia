package software.ulpgc.attendance.assignmentservice.architecture.model;

public sealed interface Assignee permits Employee, Department {
    boolean sameAs(Assignee other);
}
