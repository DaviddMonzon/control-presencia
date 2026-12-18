package software.ulpgc.attendance.presenceservice.infrastructure.adapters.dtos;

import software.ulpgc.attendance.presenceservice.architecture.model.PresenceReport;

import java.util.List;

public record PresenceReportDto(String scheduled, String worked, String overtime, String deviation, List<PresenceDto> days) {
    public static PresenceReportDto from(PresenceReport report) {
        return new PresenceReportDto(report.scheduled().toString(), report.worked().toString(), report.overtime().toString(),
                report.deviation().toString(), PresenceDto.allFrom(report.days()));
    }
}
