package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

public class Notice {
    public static String of(String path, String created) {
        if (created.isEmpty()) return "";
        return path.equals("/assignments") ? "Horario asignado a " + created + "." : "Horario «" + created + "» creado.";
    }
}
