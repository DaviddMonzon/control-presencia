package software.ulpgc.attendance.clockingapp.architecture.ports;

import software.ulpgc.attendance.clockingapp.architecture.model.ScheduledPeriod;

import java.time.LocalDate;
import java.util.List;

public interface ScheduleGateway {
    List<ScheduledPeriod> periodsOf(String code, LocalDate from, LocalDate to);
}
