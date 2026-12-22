package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import java.util.List;

public record DayPage(String date, String day, String month, String previous, String next, String today, String status, String error, List<StatusCount> counts,
                      FilterForm filter, String count, List<DayRow> rows, Pager pager, AlertPanel alerts, String here) {
}
