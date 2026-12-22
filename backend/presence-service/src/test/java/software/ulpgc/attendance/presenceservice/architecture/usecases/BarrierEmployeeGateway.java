package software.ulpgc.attendance.presenceservice.architecture.usecases;

import software.ulpgc.attendance.presenceservice.architecture.model.Employment;
import software.ulpgc.attendance.presenceservice.architecture.ports.EmployeeGateway;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

record BarrierEmployeeGateway(EmployeeGateway employees, CyclicBarrier barrier) implements EmployeeGateway {
    static BarrierEmployeeGateway of(EmployeeGateway employees) {
        return new BarrierEmployeeGateway(employees, new CyclicBarrier(employees.codes().size()));
    }

    @Override
    public Optional<Employment> employmentOf(String code) {
        try {
            barrier.await(5, TimeUnit.SECONDS);
            return employees.employmentOf(code);
        } catch (InterruptedException | BrokenBarrierException | TimeoutException e) {
            throw new IllegalStateException("Employees were not requested at the same time", e);
        }
    }

    @Override
    public List<String> codes() {
        return employees.codes();
    }
}
