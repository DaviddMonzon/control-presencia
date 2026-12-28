package software.ulpgc.attendance.reportapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.reportapp.architecture.usecases.RetrieveMonthlyClockingsUseCase;

import java.time.YearMonth;

public class DownloadClockingsEndPoint implements Handler {
    private final RetrieveMonthlyClockingsUseCase useCase;

    public DownloadClockingsEndPoint(RetrieveMonthlyClockingsUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        String code = context.pathParam("code");
        YearMonth month = YearMonth.parse(context.pathParam("month"));
        String csv = useCase.execute(code, month);
        context.contentType("text/csv; charset=utf-8").header("Content-Disposition", "attachment; filename=\"fichajes-" + code.replaceAll("[^A-Za-z0-9-]", "") + "-" + month + ".csv\"").result(csv);
    }
}
