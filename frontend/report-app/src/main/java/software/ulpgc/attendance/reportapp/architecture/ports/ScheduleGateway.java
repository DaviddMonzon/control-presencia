package software.ulpgc.attendance.reportapp.architecture.ports;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface ScheduleGateway {
    Map<String, String> namesOf(List<String> codes, LocalDate date);
}
