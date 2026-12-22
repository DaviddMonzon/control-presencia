package software.ulpgc.attendance.adminapp.architecture.model;

public sealed interface Assignee {
    boolean includes(Employee employee);

    record Person(String code) implements Assignee {
        @Override
        public boolean includes(Employee employee) {
            return code.equalsIgnoreCase(employee.code());
        }
    }

    record Department(String name) implements Assignee {
        @Override
        public boolean includes(Employee employee) {
            return name.equalsIgnoreCase(employee.department());
        }
    }
}
