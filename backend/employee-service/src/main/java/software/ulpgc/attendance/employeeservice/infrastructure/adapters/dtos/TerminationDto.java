package software.ulpgc.attendance.employeeservice.infrastructure.adapters.dtos;

import java.time.LocalDate;

public record TerminationDto(String date) {
    public LocalDate toDate() {
        return Fields.date(date, "date");
    }
}
