package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.reportapp.architecture.model.ClockingChain;
import software.ulpgc.attendance.reportapp.architecture.usecases.FakeBackend;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecordRowTest {
    private static final Query QUERY = new Query("/records", Map.of("check", "0201"));

    @Test
    void brokenChainShowsWhereItBreaks() {
        ClockingChain chain = new ClockingChain(1390, false, "a4e2ffffffff19f0", Optional.of("7c1e-0000-2d40"));
        RecordRow row = RecordRow.of(FakeBackend.ANA, Map.of("0101", Optional.of(chain)), "2026-12", QUERY);
        assertEquals("a4e2…19f0", row.head());
        assertEquals("7c1e…2d40", row.brokenAt());
        assertFalse(row.intact());
        assertEquals("/records/0101/2026-12.csv", row.csv());
    }

    @Test
    void uncheckedChainLinksToItsCheckKeepingThePreviousOnes() {
        RecordRow row = RecordRow.of(FakeBackend.ANA, Map.of(), "2026-12", QUERY);
        assertFalse(row.checked() || row.failed());
        assertEquals("/records?check=0201%2C0101", row.link());
    }

    @Test
    void chainThatCouldNotBeReadIsMarked() {
        assertTrue(RecordRow.of(FakeBackend.ANA, Map.of("0101", Optional.empty()), "2026-12", QUERY).failed());
    }
}
