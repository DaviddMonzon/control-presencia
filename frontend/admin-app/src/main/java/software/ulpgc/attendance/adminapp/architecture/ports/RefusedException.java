package software.ulpgc.attendance.adminapp.architecture.ports;

public class RefusedException extends RuntimeException {
    private final Refusal refusal;

    public RefusedException(Refusal refusal, Throwable cause) {
        super(refusal.name(), cause);
        this.refusal = refusal;
    }

    public Refusal refusal() {
        return refusal;
    }
}
