package software.ulpgc.attendance.reportapp.architecture.usecases;

import software.ulpgc.attendance.reportapp.architecture.model.ClockingChain;
import software.ulpgc.attendance.reportapp.architecture.ports.BackendException;
import software.ulpgc.attendance.reportapp.architecture.ports.ClockingGateway;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static java.util.stream.Collectors.toMap;

public class VerifyChainsUseCase {
    private final ClockingGateway clockings;

    public VerifyChainsUseCase(ClockingGateway clockings) {
        this.clockings = clockings;
    }

    public Map<String, Optional<ClockingChain>> execute(List<String> codes) {
        return codes.stream().distinct().collect(toMap(code -> code, this::chainOf));
    }

    private Optional<ClockingChain> chainOf(String code) {
        try {
            return Optional.of(clockings.chainOf(code));
        } catch (BackendException e) {
            return Optional.empty();
        }
    }
}
