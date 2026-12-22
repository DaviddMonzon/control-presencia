package software.ulpgc.attendance.clockingapp.architecture.usecases;

import software.ulpgc.attendance.clockingapp.architecture.ports.BackendException;

import java.util.Optional;
import java.util.function.Supplier;

class OptionalAnswer {
    static <T> Optional<T> of(Supplier<T> request) {
        try {
            return Optional.of(request.get());
        } catch (BackendException e) {
            return Optional.empty();
        }
    }
}
