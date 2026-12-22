package software.ulpgc.attendance.adminapp.architecture.model;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public record RotatingSchedule(String name, LocalDate start, List<Optional<Shift>> rotation) implements Schedule {
}
