package software.ulpgc.attendance.clockingservice.infrastructure.adapters.dtos;

import com.google.gson.Gson;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin.MOBILE;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingType.OUT;

class ClockingRequestDtoTest {
    @Test
    void readsTheJsonOfTheContract() {
        ClockingRequestDto request = new Gson().fromJson("{\"employee\":\"E-001\",\"type\":\"out\",\"origin\":\"MOBILE\"}", ClockingRequestDto.class);
        assertEquals("E-001", request.code());
        assertEquals(OUT, request.clockingType());
        assertEquals(MOBILE, request.clockingOrigin());
    }

    @Test
    void missingFieldsAreRejectedNamingThem() {
        ClockingRequestDto empty = new ClockingRequestDto(null, null, null);
        assertEquals("Missing employee", assertThrows(IllegalArgumentException.class, empty::code).getMessage());
        assertEquals("Missing type", assertThrows(IllegalArgumentException.class, empty::clockingType).getMessage());
        assertEquals("Missing origin", assertThrows(IllegalArgumentException.class, empty::clockingOrigin).getMessage());
    }

    @Test
    void unknownValuesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new ClockingRequestDto("E-001", "BREAK", "WEB").clockingType());
        assertThrows(IllegalArgumentException.class, () -> new ClockingRequestDto("E-001", "IN", "FAX").clockingOrigin());
    }
}
