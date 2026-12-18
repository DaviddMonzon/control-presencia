package software.ulpgc.attendance.scheduleservice.infrastructure.adapters.dtos;

import software.ulpgc.attendance.scheduleservice.architecture.model.ScheduledPeriod;

public record ScheduledPeriodDto(String label, String start, String end, boolean onCall) {
    public static ScheduledPeriodDto from(ScheduledPeriod period) {
        return new ScheduledPeriodDto(period.label(), period.start().toString(), period.end().toString(), period.onCall());
    }
}
