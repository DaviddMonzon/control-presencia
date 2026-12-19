package software.ulpgc.attendance.assignmentservice.architecture.model;

import java.time.LocalDate;
import java.util.Optional;

public record Assignment(Assignee assignee, String scheduleId, LocalDate start, Optional<LocalDate> end) {
    public Assignment {
        if (assignee == null) throw new IllegalArgumentException("Missing assignee");
        if (scheduleId == null || scheduleId.isBlank()) throw new IllegalArgumentException("Missing schedule id");
        if (start == null) throw new IllegalArgumentException("Missing start date");
        if (end == null) throw new IllegalArgumentException("Missing end date");
        if (end.filter(date -> date.isBefore(start)).isPresent())
            throw new IllegalArgumentException("End date before start date: " + end.get());
    }

    public Assignment to(Assignee other) {
        return new Assignment(other, scheduleId, start, end);
    }

    public boolean isFor(Assignee other) {
        return assignee.sameAs(other);
    }

    public boolean covers(LocalDate date) {
        return !date.isBefore(start) && end.filter(date::isAfter).isEmpty();
    }
}
