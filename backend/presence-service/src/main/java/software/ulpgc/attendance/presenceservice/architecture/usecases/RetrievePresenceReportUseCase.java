package software.ulpgc.attendance.presenceservice.architecture.usecases;

import software.ulpgc.attendance.presenceservice.architecture.model.Presence;
import software.ulpgc.attendance.presenceservice.architecture.model.PresenceReport;

import java.time.LocalDate;
import java.util.Optional;

public class RetrievePresenceReportUseCase {
    private final RetrievePresenceUseCase presence;

    public RetrievePresenceReportUseCase(RetrievePresenceUseCase presence) {
        this.presence = presence;
    }

    public PresenceReport execute(String code, LocalDate from, LocalDate to) {
        if (to.isBefore(from)) throw new IllegalArgumentException("Period ends before it starts: " + from + " - " + to);
        return new PresenceReport(from.datesUntil(to.plusDays(1)).flatMap(date -> presenceOf(code, date).stream()).toList());
    }

    private Optional<Presence> presenceOf(String code, LocalDate date) {
        try {
            return Optional.of(presence.execute(code, date));
        } catch (InactiveEmployeeException | ScheduleNotAssignedException e) {
            return Optional.empty();
        }
    }
}
