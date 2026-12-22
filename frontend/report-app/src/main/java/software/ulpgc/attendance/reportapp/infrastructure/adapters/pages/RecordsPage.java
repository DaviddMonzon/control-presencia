package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import java.util.List;

public record RecordsPage(String month, String maxMonth, FilterForm filter, String check, String count, String checkAll, String checkAllLabel, List<RecordRow> rows, Pager pager,
                          List<RecordRow> broken, boolean allIntact) {
}
