package software.ulpgc.attendance.presenceservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.presenceservice.architecture.model.PresenceReport;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.attendance.presenceservice.infrastructure.adapters.dtos.PresenceDtoTest.PRESENCE;

class PresenceReportDtoTest {
    @Test
    void writesTheTotalsAndEachDay() {
        PresenceReport report = new PresenceReport(List.of(PRESENCE, PRESENCE));
        assertEquals(new PresenceReportDto("PT14H", "PT13H40M", "PT0S", "PT-20M", List.of(PresenceDto.from(PRESENCE), PresenceDto.from(PRESENCE))),
                PresenceReportDto.from(report));
    }

    @Test
    void emptyReportHasZeroTotals() {
        assertEquals(new PresenceReportDto("PT0S", "PT0S", "PT0S", "PT0S", List.of()), PresenceReportDto.from(new PresenceReport(List.of())));
    }
}
