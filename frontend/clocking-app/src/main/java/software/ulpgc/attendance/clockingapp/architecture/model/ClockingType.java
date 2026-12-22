package software.ulpgc.attendance.clockingapp.architecture.model;

public enum ClockingType {
    IN, OUT;

    public ClockingType opposite() {
        return this == IN ? OUT : IN;
    }
}
