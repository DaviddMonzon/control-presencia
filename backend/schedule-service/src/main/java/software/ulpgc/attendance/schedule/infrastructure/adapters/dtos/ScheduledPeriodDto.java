package software.ulpgc.attendance.schedule.infrastructure.adapters.dtos;

import software.ulpgc.attendance.schedule.architecture.model.ScheduledPeriod;

public record ScheduledPeriodDto(String label, String start, String end) {
    public static ScheduledPeriodDto from(ScheduledPeriod period) {
        return new ScheduledPeriodDto(period.label(), period.start().toString(), period.end().toString());
    }
}
