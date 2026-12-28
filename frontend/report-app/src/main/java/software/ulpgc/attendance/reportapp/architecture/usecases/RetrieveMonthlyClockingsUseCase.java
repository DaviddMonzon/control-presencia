package software.ulpgc.attendance.reportapp.architecture.usecases;

import software.ulpgc.attendance.reportapp.architecture.ports.ClockingGateway;

import java.time.YearMonth;

public class RetrieveMonthlyClockingsUseCase {
    private final ClockingGateway clockings;

    public RetrieveMonthlyClockingsUseCase(ClockingGateway clockings) {
        this.clockings = clockings;
    }

    public String execute(String code, YearMonth month) {
        return clockings.csvOf(code, month);
    }
}
