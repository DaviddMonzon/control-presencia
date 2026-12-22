package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.reportapp.architecture.model.ClockingChain;
import software.ulpgc.attendance.reportapp.architecture.model.Employee;

import java.util.Map;
import java.util.Optional;

public record RecordRow(String code, String name, String clockings, boolean checked, boolean intact, boolean failed, String head, String brokenAt, String link, String csv) {
    public static RecordRow of(Employee employee, Map<String, Optional<ClockingChain>> chains, String month, Query query) {
        String csv = "/records/" + employee.code() + "/" + month + ".csv";
        Optional<ClockingChain> chain = chains.getOrDefault(employee.code(), Optional.empty());
        return new RecordRow(employee.code(), employee.name(), chain.map(ClockingChain::clockings).map(String::valueOf).orElse("—"), chain.isPresent(),
                chain.map(ClockingChain::intact).orElse(false), chains.containsKey(employee.code()) && chain.isEmpty(), chain.map(found -> shortened(found.head())).orElse("—"),
                chain.flatMap(ClockingChain::brokenAt).map(RecordRow::shortened).orElse(""), linkTo(employee.code(), query), csv);
    }

    private static String linkTo(String code, Query query) {
        return query.with("check", query.get("check").isEmpty() ? code : query.get("check") + "," + code).toString();
    }

    private static String shortened(String hash) {
        return hash.length() <= 9 ? hash : hash.substring(0, 4) + "…" + hash.substring(hash.length() - 4);
    }
}
