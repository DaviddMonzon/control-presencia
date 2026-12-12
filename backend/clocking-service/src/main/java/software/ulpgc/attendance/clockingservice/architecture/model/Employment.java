package software.ulpgc.attendance.clockingservice.architecture.model;

import java.time.LocalDate;
import java.util.Optional;

public record Employment(LocalDate hiredOn, Optional<LocalDate> leftOn) {
    public Employment {
        if (hiredOn == null) throw new IllegalArgumentException("Missing hire date");
        if (leftOn == null) throw new IllegalArgumentException("Missing leaving date");
        if (leftOn.filter(date -> date.isBefore(hiredOn)).isPresent())
            throw new IllegalArgumentException("Leaving date before hire date: " + leftOn.get());
    }

    public boolean covers(LocalDate date) {
        return !date.isBefore(hiredOn) && leftOn.filter(date::isAfter).isEmpty();
    }
}
