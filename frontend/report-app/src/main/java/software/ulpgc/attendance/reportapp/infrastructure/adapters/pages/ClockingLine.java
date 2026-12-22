package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.reportapp.architecture.model.Clocking;

public record ClockingLine(String time, String type, String origin) {
    public static ClockingLine of(Clocking clocking) {
        return new ClockingLine(SpanishText.date(clocking.time(), "HH:mm"), clocking.in() ? "Entrada" : "Salida", originOf(clocking.origin()));
    }

    private static String originOf(String origin) {
        return switch (origin) {
            case "TERMINAL" -> "Terminal";
            case "MOBILE" -> "Móvil";
            default -> "Web";
        };
    }
}
