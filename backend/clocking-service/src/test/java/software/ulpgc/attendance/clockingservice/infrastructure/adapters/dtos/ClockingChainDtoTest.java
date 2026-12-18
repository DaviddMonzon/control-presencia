package software.ulpgc.attendance.clockingservice.infrastructure.adapters.dtos;

import com.google.gson.Gson;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;
import software.ulpgc.attendance.clockingservice.architecture.model.ClockingChain;
import software.ulpgc.attendance.clockingservice.architecture.model.Seal;
import software.ulpgc.attendance.clockingservice.architecture.model.SealedClocking;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin.TERMINAL;

class ClockingChainDtoTest {
    private final Clocking entry = Clocking.in("E-001", LocalDateTime.of(2026, 1, 5, 8, 0), TERMINAL);

    @Test
    void intactChainHasNoBrokenLink() {
        ClockingChain chain = new ClockingChain(List.of(SealedClocking.of("c-1", entry, Seal.initial())));
        assertEquals("{\"clockings\":1,\"intact\":true}", new Gson().toJson(ClockingChainDto.from(chain)));
    }

    @Test
    void brokenChainNamesItsFirstBrokenLink() {
        ClockingChain chain = new ClockingChain(List.of(new SealedClocking("c-1", entry, Seal.initial(), Seal.initial())));
        assertEquals("{\"clockings\":1,\"intact\":false,\"brokenAt\":\"c-1\"}", new Gson().toJson(ClockingChainDto.from(chain)));
    }
}
