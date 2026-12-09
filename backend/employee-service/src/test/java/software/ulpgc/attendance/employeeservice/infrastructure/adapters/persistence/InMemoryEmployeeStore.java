package software.ulpgc.attendance.employeeservice.infrastructure.adapters.persistence;

import software.ulpgc.attendance.employeeservice.architecture.model.Employee;
import software.ulpgc.attendance.employeeservice.architecture.ports.EmployeeStore;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class InMemoryEmployeeStore implements EmployeeStore {
    private final Map<String, Employee> employees = Collections.synchronizedMap(new LinkedHashMap<>());

    @Override
    public void save(Employee employee) {
        if (employees.putIfAbsent(keyOf(employee.code()), employee) != null)
            throw new IllegalStateException("Duplicated code: " + employee.code());
    }

    @Override
    public void update(Employee employee) {
        employees.replace(keyOf(employee.code()), employee);
    }

    @Override
    public Optional<Employee> load(String code) {
        return Optional.ofNullable(employees.get(keyOf(code)));
    }

    @Override
    public List<Employee> all() {
        synchronized (employees) {
            return List.copyOf(employees.values());
        }
    }

    private static String keyOf(String code) {
        return code.toLowerCase(Locale.ROOT);
    }
}
