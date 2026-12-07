package software.ulpgc.attendance.schedule.infrastructure.adapters.dtos;

public class Fields {
    public static <T> T required(T value, String name) {
        if (value == null) throw new IllegalArgumentException("Missing " + name);
        return value;
    }
}
