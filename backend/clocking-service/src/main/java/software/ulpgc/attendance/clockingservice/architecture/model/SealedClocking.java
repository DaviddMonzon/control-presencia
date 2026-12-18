package software.ulpgc.attendance.clockingservice.architecture.model;

public record SealedClocking(String id, Clocking clocking, Seal previous, Seal seal) {
    public SealedClocking {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Missing id");
        if (clocking == null) throw new IllegalArgumentException("Missing clocking");
        if (previous == null) throw new IllegalArgumentException("Missing previous seal");
        if (seal == null) throw new IllegalArgumentException("Missing seal");
    }

    public static SealedClocking of(String id, Clocking clocking, Seal previous) {
        return new SealedClocking(id, clocking, previous, previous.next(id, clocking));
    }

    public boolean isIntact() {
        return previous.next(id, clocking).equals(seal);
    }
}
