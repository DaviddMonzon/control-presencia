package software.ulpgc.attendance.clockingservice.infrastructure.adapters.persistence;

import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;
import software.ulpgc.attendance.clockingservice.architecture.model.ClockingChain;
import software.ulpgc.attendance.clockingservice.architecture.model.Seal;
import software.ulpgc.attendance.clockingservice.architecture.model.SealedClocking;
import software.ulpgc.attendance.clockingservice.architecture.ports.ClockingStore;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Stream;

import static java.util.Comparator.comparing;
import static java.util.stream.Collectors.toMap;

public class InMemoryClockingStore implements ClockingStore {
    private final Map<String, SealedClocking> clockings = new LinkedHashMap<>();

    public void save(String id, Clocking clocking) {
        save(SealedClocking.of(id, clocking, chainOf(clocking.employee()).links().stream()
                .map(SealedClocking::seal).reduce((first, second) -> second).orElse(Seal.initial())));
    }

    @Override
    public void save(SealedClocking clocking) {
        if (clockings.containsKey(clocking.id())) throw new IllegalStateException("Duplicated clocking: " + clocking.id());
        clockings.put(clocking.id(), clocking);
    }

    @Override
    public Optional<Clocking> load(String id) {
        return Optional.ofNullable(clockings.get(id)).map(SealedClocking::clocking);
    }

    @Override
    public Map<String, Clocking> all() {
        return Collections.unmodifiableMap(byId(clockings.values().stream()));
    }

    @Override
    public Optional<SealedClocking> lastOf(String employee) {
        return clockings.values().stream().filter(sealed -> sealed.clocking().isOf(employee)).reduce((first, second) -> second);
    }

    @Override
    public Optional<Clocking> previousOf(String employee, LocalDateTime time) {
        return clockingsOf(employee).filter(clocking -> !clocking.time().isAfter(time)).max(comparing(Clocking::time));
    }

    @Override
    public Optional<Clocking> nextOf(String employee, LocalDateTime time) {
        return clockingsOf(employee).filter(clocking -> clocking.time().isAfter(time)).min(comparing(Clocking::time));
    }

    private Stream<Clocking> clockingsOf(String employee) {
        return clockings.values().stream().map(SealedClocking::clocking).filter(clocking -> clocking.isOf(employee));
    }

    @Override
    public Map<String, Clocking> of(String employee, LocalDateTime from, LocalDateTime to) {
        return byId(sealedOf(employee, from, to).stream());
    }

    @Override
    public List<SealedClocking> sealedOf(String employee, LocalDateTime from, LocalDateTime to) {
        return clockings.values().stream()
                .filter(sealed -> sealed.clocking().isOf(employee) && sealed.clocking().isBetween(from, to))
                .sorted(comparing(sealed -> sealed.clocking().time()))
                .toList();
    }

    @Override
    public ClockingChain chainOf(String employee) {
        return new ClockingChain(clockings.values().stream().filter(sealed -> sealed.clocking().isOf(employee)).toList());
    }

    private static Map<String, Clocking> byId(Stream<SealedClocking> clockings) {
        return clockings.collect(toMap(SealedClocking::id, SealedClocking::clocking, (first, second) -> first, LinkedHashMap::new));
    }
}
