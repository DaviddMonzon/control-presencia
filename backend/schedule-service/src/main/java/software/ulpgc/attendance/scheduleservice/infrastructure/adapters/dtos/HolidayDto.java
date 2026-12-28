package software.ulpgc.attendance.scheduleservice.infrastructure.adapters.dtos;

import software.ulpgc.attendance.scheduleservice.architecture.model.Holiday;

import java.time.LocalDate;

import static software.ulpgc.attendance.scheduleservice.infrastructure.adapters.dtos.Fields.required;

public record HolidayDto(String date, String name) {
    public static HolidayDto from(Holiday holiday) {
        return new HolidayDto(holiday.date().toString(), holiday.name());
    }

    public Holiday toHoliday() {
        return new Holiday(LocalDate.parse(required(date, "date")), name);
    }
}
