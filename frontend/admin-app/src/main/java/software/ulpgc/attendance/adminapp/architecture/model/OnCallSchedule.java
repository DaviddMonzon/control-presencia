package software.ulpgc.attendance.adminapp.architecture.model;

import java.time.LocalDate;

public record OnCallSchedule(String name, LocalDate start, int every, TimeSlot slot) implements Schedule {
}
