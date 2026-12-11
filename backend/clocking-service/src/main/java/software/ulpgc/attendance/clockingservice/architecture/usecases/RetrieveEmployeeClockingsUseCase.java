package software.ulpgc.attendance.clockingservice.architecture.usecases;

import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;
import software.ulpgc.attendance.clockingservice.architecture.ports.ClockingStore;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import static java.util.Comparator.comparing;
import static java.util.stream.Collectors.toMap;

public class RetrieveEmployeeClockingsUseCase {
    private final ClockingStore store;

    public RetrieveEmployeeClockingsUseCase(ClockingStore store) {
        this.store = store;
    }

    public Map<String, Clocking> execute(String code, LocalDateTime from, LocalDateTime to) {
        if (!to.isAfter(from)) throw new IllegalArgumentException("Period ends before it starts: " + from + " - " + to);
        return store.all().entrySet().stream()
                .filter(entry -> entry.getValue().isOf(code) && entry.getValue().isBetween(from, to))
                .sorted(Map.Entry.comparingByValue(comparing(Clocking::time)))
                .collect(toMap(Map.Entry::getKey, Map.Entry::getValue, (first, second) -> first, LinkedHashMap::new));
    }
}
