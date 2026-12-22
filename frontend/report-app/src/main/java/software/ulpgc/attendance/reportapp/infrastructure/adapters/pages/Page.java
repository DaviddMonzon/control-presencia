package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import java.util.List;

public record Page<T>(List<T> items, int number, int total) {
    private static final int SIZE = 50;

    public static <T> Page<T> of(List<T> all, int requested) {
        int number = Math.clamp(requested, 1, lastOf(all.size()));
        return new Page<>(all.stream().skip((number - 1L) * SIZE).limit(SIZE).toList(), number, all.size());
    }

    public int last() {
        return lastOf(total);
    }

    public int first() {
        return (number - 1) * SIZE + 1;
    }

    private static int lastOf(int total) {
        return Math.max(1, Math.ceilDiv(total, SIZE));
    }
}
