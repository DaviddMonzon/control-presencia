package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NoticeTest {
    @Test
    void namesWhatHasBeenCreated() {
        assertEquals("Horario «Tienda» creado.", Notice.of("/schedules", "Tienda"));
        assertEquals("Horario asignado a Ana Suárez.", Notice.of("/assignments", "Ana Suárez"));
        assertEquals("", Notice.of("/schedules", ""));
    }
}
