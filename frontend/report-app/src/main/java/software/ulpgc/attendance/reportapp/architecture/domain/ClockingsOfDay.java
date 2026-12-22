package software.ulpgc.attendance.reportapp.architecture.domain;

import software.ulpgc.attendance.reportapp.architecture.model.Clocking;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

public class ClockingsOfDay {
    private final List<Clocking> clockings;

    public ClockingsOfDay(List<Clocking> clockings) {
        this.clockings = clockings.stream().sorted(Comparator.comparing(Clocking::time)).toList();
    }

    public List<Clocking> on(LocalDate date) {
        return IntStream.range(0, clockings.size()).filter(index -> dayOf(index).equals(date)).mapToObj(clockings::get).toList();
    }

    private LocalDate dayOf(int index) {
        boolean closesPrevious = index > 0 && !clockings.get(index).in() && clockings.get(index - 1).in();
        return clockings.get(closesPrevious ? index - 1 : index).time().toLocalDate();
    }
}
