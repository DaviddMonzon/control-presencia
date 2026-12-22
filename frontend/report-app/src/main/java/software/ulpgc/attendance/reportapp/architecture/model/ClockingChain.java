package software.ulpgc.attendance.reportapp.architecture.model;

import java.util.Optional;

public record ClockingChain(int clockings, boolean intact, String head, Optional<String> brokenAt) {
}
