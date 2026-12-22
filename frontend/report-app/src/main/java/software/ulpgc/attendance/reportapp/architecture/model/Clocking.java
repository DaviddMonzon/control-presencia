package software.ulpgc.attendance.reportapp.architecture.model;

import java.time.LocalDateTime;

public record Clocking(LocalDateTime time, boolean in, String origin) {
}
