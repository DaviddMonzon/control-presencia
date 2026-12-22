package software.ulpgc.attendance.reportapp.architecture.usecases;

import software.ulpgc.attendance.reportapp.architecture.domain.ClockingsOfDay;
import software.ulpgc.attendance.reportapp.architecture.model.Clocking;
import software.ulpgc.attendance.reportapp.architecture.ports.ClockingGateway;

import java.time.LocalDate;
import java.util.List;

public class RetrieveClockingsUseCase {
    private final ClockingGateway clockings;

    public RetrieveClockingsUseCase(ClockingGateway clockings) {
        this.clockings = clockings;
    }

    public List<Clocking> execute(String code, LocalDate date) {
        return new ClockingsOfDay(clockings.clockingsBetween(code, date.minusDays(1), date.plusDays(2))).on(date);
    }
}
