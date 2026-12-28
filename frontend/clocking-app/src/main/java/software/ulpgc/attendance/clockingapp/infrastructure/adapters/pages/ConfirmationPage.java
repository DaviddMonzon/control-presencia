package software.ulpgc.attendance.clockingapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.clockingapp.architecture.model.RegisteredClocking;

public record ConfirmationPage(String code, String name, String department, String time, String message, String status, boolean wrong) {
    public static ConfirmationPage of(RegisteredClocking registered) {
        String time = SpanishTime.time(registered.clocking().time());
        return new ConfirmationPage(registered.employee().code(), registered.employee().name(), registered.employee().department(), time,
                (registered.clocking().isIn() ? "Entrada" : "Salida") + " registrada a las " + time,
                registered.status().map(registered.clocking().isIn() ? StatusText::afterClocking : StatusText::afterExit).orElse(""), registered.status().filter(StatusText::isWrong).isPresent());
    }
}
