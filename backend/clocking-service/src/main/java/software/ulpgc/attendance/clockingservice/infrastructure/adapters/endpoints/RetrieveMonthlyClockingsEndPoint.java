package software.ulpgc.attendance.clockingservice.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.clockingservice.architecture.usecases.RetrieveMonthlyClockingsUseCase;
import software.ulpgc.attendance.clockingservice.infrastructure.adapters.dtos.ClockingCsv;

import java.time.YearMonth;

import static software.ulpgc.attendance.clockingservice.infrastructure.adapters.dtos.Fields.month;

public class RetrieveMonthlyClockingsEndPoint implements Handler {
    private final RetrieveMonthlyClockingsUseCase useCase;

    public RetrieveMonthlyClockingsEndPoint(RetrieveMonthlyClockingsUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        String code = context.pathParam("code");
        YearMonth month = month(context.pathParam("month"), "month");
        String csv = ClockingCsv.write(useCase.execute(code, month));
        context.contentType("text/csv; charset=utf-8")
                .header("Content-Disposition", "attachment; filename=\"clockings-" + code + "-" + month + ".csv\"").result(csv);
    }
}
