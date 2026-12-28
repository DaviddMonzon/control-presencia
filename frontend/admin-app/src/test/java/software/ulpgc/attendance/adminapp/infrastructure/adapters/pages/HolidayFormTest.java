package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.adminapp.architecture.model.Holiday;

import java.time.LocalDate;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HolidayFormTest {
    @Test
    void completeFormIsAHoliday() {
        HolidayForm form = new HolidayForm("2026-12-25", "Navidad");
        assertEquals(Map.of(), form.validate());
        assertEquals(new Holiday(LocalDate.of(2026, 12, 25), "Navidad"), form.toHoliday());
    }

    @Test
    void explainsWhatIsMissing() {
        assertEquals(Map.of("date", "Falta la fecha.", "name", "Falta el nombre."), new HolidayForm("", "").validate());
        assertEquals(Map.of("date", "Esa fecha no existe."), new HolidayForm("2026-02-30", "Navidad").validate());
    }
}
