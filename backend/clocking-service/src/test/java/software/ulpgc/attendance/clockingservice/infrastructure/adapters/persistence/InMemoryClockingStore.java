package software.ulpgc.attendance.clockingservice.infrastructure.adapters.persistence;

import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;
import software.ulpgc.attendance.clockingservice.architecture.ports.ClockingStore;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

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
}
