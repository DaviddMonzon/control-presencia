package software.ulpgc.attendance.presenceservice.architecture.usecases;

import software.ulpgc.attendance.presenceservice.architecture.model.Presence;
import software.ulpgc.attendance.presenceservice.architecture.model.PresenceReport;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;

import static java.time.temporal.ChronoUnit.DAYS;

public class RetrievePresenceReportUseCase {
    private static final int MAX_DAYS = 31;
    private final RetrievePresenceUseCase presence;
    private final Clock clock;

    public RetrievePresenceReportUseCase(RetrievePresenceUseCase presence, Clock clock) {
        this.presence = presence;
        this.clock = clock;
    }

    public PresenceReport execute(String code, LocalDate from, LocalDate to) {
        if (to.isBefore(from)) throw new IllegalArgumentException("Period ends before it starts: " + from + " - " + to);
        if (DAYS.between(from, to) >= MAX_DAYS) throw new IllegalArgumentException("Period longer than " + MAX_DAYS + " days");
        if (from.isAfter(today())) throw new FutureDateException(from);
        return new PresenceReport(from.datesUntil(lastOf(to).plusDays(1)).flatMap(date -> presenceOf(code, date).stream()).toList());
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    private LocalDate lastOf(LocalDate to) {
        return to.isAfter(today()) ? today() : to;
    }

    private Optional<Presence> presenceOf(String code, LocalDate date) {
        try {
            return Optional.of(presence.execute(code, date));
        } catch (InactiveEmployeeException | ScheduleNotAssignedException e) {
            return Optional.empty();
        }
    }
}
