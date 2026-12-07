package software.ulpgc.attendance.schedule.infrastructure.adapters.persistence;

import com.google.gson.Gson;
import software.ulpgc.attendance.schedule.architecture.model.Schedule;
import software.ulpgc.attendance.schedule.infrastructure.adapters.dtos.ScheduleDto;

public class JsonScheduleSerializer {
    private final Gson gson = new Gson();

    public String serialize(Schedule schedule) {
        return gson.toJson(ScheduleDto.from(null, schedule));
    }

    public Schedule deserialize(String json) {
        return gson.fromJson(json, ScheduleDto.class).toSchedule();
    }
}
