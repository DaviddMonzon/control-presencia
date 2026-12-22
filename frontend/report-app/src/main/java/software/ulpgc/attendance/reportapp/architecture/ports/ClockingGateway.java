package software.ulpgc.attendance.reportapp.architecture.ports;

import software.ulpgc.attendance.reportapp.architecture.model.Clocking;
import software.ulpgc.attendance.reportapp.architecture.model.ClockingChain;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

public interface ClockingGateway {
    List<Clocking> clockingsBetween(String code, LocalDate from, LocalDate to);

    ClockingChain chainOf(String code);

    String csvOf(String code, YearMonth month);
}
