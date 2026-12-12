package software.ulpgc.attendance.clockingservice.infrastructure.adapters.persistence;

import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;
import software.ulpgc.attendance.clockingservice.architecture.ports.ClockingStore;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import static java.util.Comparator.comparing;
import static java.util.stream.Collectors.toMap;

public class InMemoryClockingStore implements ClockingStore {
    private final Map<String, Clocking> clockings = new LinkedHashMap<>();

    @Override
    public void save(String id, Clocking clocking) {
        if (clockings.containsKey(id)) throw new IllegalStateException("Duplicated clocking: " + id);
        clockings.put(id, clocking);
    }

    @Override
    public Optional<Clocking> load(String id) {
        return Optional.ofNullable(clockings.get(id));
    }

    @Override
    public Map<String, Clocking> all() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(clockings));
    }

    @Override
    public Optional<Clocking> lastOf(String employee) {
        return clockings.values().stream().filter(clocking -> clocking.isOf(employee)).max(comparing(Clocking::time));
    }

    @Override
    public Map<String, Clocking> of(String employee, LocalDateTime from, LocalDateTime to) {
        return clockings.entrySet().stream()
                .filter(entry -> entry.getValue().isOf(employee) && entry.getValue().isBetween(from, to))
                .sorted(Map.Entry.comparingByValue(comparing(Clocking::time)))
                .collect(toMap(Map.Entry::getKey, Map.Entry::getValue, (first, second) -> first, LinkedHashMap::new));
    }
}
