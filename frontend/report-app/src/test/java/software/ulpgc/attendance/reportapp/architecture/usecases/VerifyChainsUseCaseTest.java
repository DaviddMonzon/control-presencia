package software.ulpgc.attendance.reportapp.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.reportapp.architecture.model.ClockingChain;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class VerifyChainsUseCaseTest {
    @Test
    void chainThatCannotBeReadIsEmpty() {
        FakeBackend backend = new FakeBackend();
        ClockingChain chain = new ClockingChain(2, true, "ab", Optional.empty());
        backend.chains.put("0101", chain);
        assertEquals(Map.of("0101", Optional.of(chain), "0201", Optional.empty()), new VerifyChainsUseCase(backend).execute(List.of("0101", "0201", "0101")));
    }
}
