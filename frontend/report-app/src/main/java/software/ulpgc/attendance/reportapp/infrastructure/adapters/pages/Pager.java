package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import java.util.List;
import java.util.stream.IntStream;

public record Pager(String range, String previous, String next, List<Step> steps) {
    public record Step(String label, String link, boolean current) {
    }

    public static Pager of(Page<?> page, Query query) {
        return new Pager(rangeOf(page), linkTo(page.number() - 1, page, query), linkTo(page.number() + 1, page, query), stepsOf(page, query));
    }

    private static String rangeOf(Page<?> page) {
        return page.last() == 1 ? page.total() + " en total" : page.first() + "–" + (page.first() + page.items().size() - 1) + " de " + page.total();
    }

    private static String linkTo(int number, Page<?> page, Query query) {
        return number < 1 || number > page.last() ? "" : query.linkTo("page", String.valueOf(number));
    }

    private static List<Step> stepsOf(Page<?> page, Query query) {
        if (page.last() == 1) return List.of();
        return IntStream.rangeClosed(1, page.last()).filter(number -> isShown(number, page) || isShown(number - 1, page))
                .mapToObj(number -> isShown(number, page) ? new Step(String.valueOf(number), linkTo(number, page, query), number == page.number()) : new Step("…", "", false))
                .toList();
    }

    private static boolean isShown(int number, Page<?> page) {
        return number == 1 || number == page.last() || Math.abs(number - page.number()) <= 1;
    }
}
