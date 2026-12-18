package software.ulpgc.attendance.clockingservice.infrastructure.adapters.dtos;

import software.ulpgc.attendance.clockingservice.architecture.model.SealedClocking;

import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME;
import static java.util.stream.Collectors.joining;

public class ClockingCsv {
    private static final String HEADER = "id,employee,time,type,origin,previous,seal";
    private static final String LINE_BREAK = "\r\n";
    private static final Pattern SPECIAL = Pattern.compile("[\",\r\n]");

    public static String write(List<SealedClocking> clockings) {
        return Stream.concat(Stream.of(HEADER), clockings.stream().map(ClockingCsv::row)).collect(joining(LINE_BREAK, "", LINE_BREAK));
    }

    private static String row(SealedClocking sealed) {
        return Stream.of(sealed.id(), sealed.clocking().employee(), sealed.clocking().time().format(ISO_LOCAL_DATE_TIME),
                        sealed.clocking().type().name(), sealed.clocking().origin().name(), sealed.previous().hash(), sealed.seal().hash())
                .map(ClockingCsv::field).collect(joining(","));
    }

    private static String field(String value) {
        return SPECIAL.matcher(value).find() ? "\"" + value.replace("\"", "\"\"") + "\"" : value;
    }
}
