package software.ulpgc.attendance.clockingservice.infrastructure.adapters.dtos;

import software.ulpgc.attendance.clockingservice.architecture.model.ClockingChain;
import software.ulpgc.attendance.clockingservice.architecture.model.SealedClocking;

public record ClockingChainDto(int clockings, boolean intact, String head, String brokenAt) {
    public static ClockingChainDto from(ClockingChain chain) {
        return new ClockingChainDto(chain.size(), chain.isIntact(), chain.head().hash(),
                chain.firstBrokenLink().map(SealedClocking::id).orElse(null));
    }
}
