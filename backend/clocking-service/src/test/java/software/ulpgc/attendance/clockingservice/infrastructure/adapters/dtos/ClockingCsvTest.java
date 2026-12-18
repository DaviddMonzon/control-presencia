package software.ulpgc.attendance.clockingservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;
import software.ulpgc.attendance.clockingservice.architecture.model.Seal;
import software.ulpgc.attendance.clockingservice.architecture.model.SealedClocking;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin.MOBILE;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin.TERMINAL;

class ClockingCsvTest {
    private static final String HEADER = "id,employee,time,type,origin,previous,seal\r\n";
    private final SealedClocking entry = SealedClocking.of("c-1", Clocking.in("E-001", LocalDateTime.of(2026, 1, 5, 8, 0), TERMINAL), Seal.initial());

    @Test
    void writesOnlyTheHeaderWithoutClockings() {
        assertEquals(HEADER, ClockingCsv.write(List.of()));
    }

    @Test
    void writesOneLineForEachClockingWithItsSealsAndTheTimeWithSeconds() {
        SealedClocking exit = SealedClocking.of("c-2", Clocking.out("E-001", LocalDateTime.of(2026, 1, 5, 15, 0, 30), MOBILE), entry.seal());
        assertEquals(HEADER
                + "c-1,E-001,2026-01-05T08:00:00,IN,TERMINAL," + Seal.initial().hash() + "," + entry.seal().hash() + "\r\n"
                + "c-2,E-001,2026-01-05T15:00:30,OUT,MOBILE," + entry.seal().hash() + "," + exit.seal().hash() + "\r\n",
                ClockingCsv.write(List.of(entry, exit)));
    }

    @Test
    void quotesFieldsWithCommasOrQuotes() {
        SealedClocking odd = SealedClocking.of("c-1", Clocking.in("E,\"1\"", LocalDateTime.of(2026, 1, 5, 8, 0), TERMINAL), Seal.initial());
        assertEquals(HEADER + "c-1,\"E,\"\"1\"\"\",2026-01-05T08:00:00,IN,TERMINAL," + Seal.initial().hash() + "," + odd.seal().hash() + "\r\n",
                ClockingCsv.write(List.of(odd)));
    }
}
