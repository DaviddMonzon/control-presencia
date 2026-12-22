package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import java.util.List;

public record AlertPanel(boolean available, int count, List<AlertLine> lines) {
    public static AlertPanel of(List<AlertLine> lines) {
        return new AlertPanel(true, lines.size(), lines);
    }

    public static AlertPanel unavailable() {
        return new AlertPanel(false, 0, List.of());
    }
}
