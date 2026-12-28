package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.adminapp.architecture.model.Holiday;

import java.time.LocalDate;
import java.util.Map;

public record HolidayForm(String date, String name) {
    public static HolidayForm of(Form form) {
        return new HolidayForm(form.get("date"), form.get("name"));
    }

    public Map<String, String> validate() {
        return new Errors().checkDate(date, "date", "Falta la fecha.").check(!name.isEmpty(), "name", "Falta el nombre.").all();
    }

    public Holiday toHoliday() {
        return new Holiday(LocalDate.parse(date), name);
    }
}
