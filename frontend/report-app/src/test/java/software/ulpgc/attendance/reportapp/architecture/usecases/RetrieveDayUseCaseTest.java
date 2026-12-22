package software.ulpgc.attendance.reportapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.reportapp.architecture.model.EmployeeFilter;
import software.ulpgc.attendance.reportapp.architecture.model.EmployeePresence;
import software.ulpgc.attendance.reportapp.architecture.model.PresenceStatus;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RetrieveDayUseCaseTest {
    private static final LocalDate DAY = LocalDate.of(2026, 12, 18);
    private final FakeBackend backend = new FakeBackend();

    private List<EmployeePresence> day(EmployeeFilter filter) {
        return new RetrieveDayUseCase(backend, backend).execute(DAY, filter);
    }

    @Test
    void pendingSituationsComeFirst() {
        backend.presences.put("0101", FakeBackend.presence(DAY, PresenceStatus.PRESENT, 7, 7));
        backend.presences.put("0201", FakeBackend.presence(DAY, PresenceStatus.ABSENT, 8, 0));
        assertEquals(List.of(FakeBackend.MARTA, FakeBackend.ANA), day(new EmployeeFilter("", "")).stream().map(EmployeePresence::employee).toList());
    }

    @Test
    void employeesWithoutPresenceAreLeftOut() {
        assertEquals(List.of(), day(new EmployeeFilter("", "")));
    }

    @Test
    void appliesTheFilter() {
        backend.presences.put("0101", FakeBackend.presence(DAY, PresenceStatus.PRESENT, 7, 7));
        assertEquals(List.of(), day(new EmployeeFilter("", "Planta")));
    }
}
