package software.ulpgc.attendance.scheduleservice.infrastructure.adapters.persistence;

import software.ulpgc.attendance.scheduleservice.architecture.model.Holiday;
import software.ulpgc.attendance.scheduleservice.architecture.ports.HolidayStore;
import software.ulpgc.attendance.scheduleservice.architecture.usecases.HolidayAlreadyExistsException;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class InMemoryHolidayStore implements HolidayStore {
    private final Map<String, Map<LocalDate, Holiday>> holidays = new HashMap<>();

    @Override
    public void save(String schedule, Holiday holiday) {
        if (holidays.computeIfAbsent(schedule, id -> new TreeMap<>()).putIfAbsent(holiday.date(), holiday) != null)
            throw new HolidayAlreadyExistsException(holiday.date());
    }

    @Override
    public List<Holiday> of(String schedule) {
        return List.copyOf(holidays.getOrDefault(schedule, Map.of()).values());
    }
}
