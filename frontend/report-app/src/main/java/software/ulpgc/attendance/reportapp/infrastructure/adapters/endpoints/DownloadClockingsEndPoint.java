package software.ulpgc.attendance.reportapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.reportapp.architecture.ports.ClockingGateway;

import java.time.YearMonth;

public class DownloadClockingsEndPoint implements Handler {
    private final ClockingGateway clockings;

    public DownloadClockingsEndPoint(ClockingGateway clockings) {
        this.clockings = clockings;
    }

    @Override
    public void handle(Context context) {
        String code = context.pathParam("code");
        YearMonth month = YearMonth.parse(context.pathParam("month"));
        String csv = clockings.csvOf(code, month);
        context.contentType("text/csv; charset=utf-8").header("Content-Disposition", "attachment; filename=\"fichajes-" + code.replaceAll("[^A-Za-z0-9-]", "") + "-" + month + ".csv\"").result(csv);
    }
}
