package software.ulpgc.attendance.reportapp.architecture.ports;

import software.ulpgc.attendance.reportapp.architecture.model.Incident;
import software.ulpgc.attendance.reportapp.architecture.model.Period;
import software.ulpgc.attendance.reportapp.architecture.model.Presence;
import software.ulpgc.attendance.reportapp.architecture.model.PresenceReport;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface PresenceGateway {
    Map<String, Presence> on(LocalDate date);

    PresenceReport reportOf(String code, Period period);

    Map<String, List<Incident>> incidentsIn(Period period);
}
