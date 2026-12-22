package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.adminapp.architecture.model.Employee;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EmployeeFormTest {
    @Test
    void validFormIsAnEmployee() {
        EmployeeForm form = new EmployeeForm("0403", "Sara", "Ramos", "Urgencias", "", "2027-01-04");
        assertEquals(Map.of(), form.validate());
        assertEquals(new Employee("0403", "Sara", "Ramos", "Urgencias", LocalDate.of(2027, 1, 4), Optional.empty()), form.toEmployee());
    }

    @Test
    void codeIsKeptInCapitals() {
        assertEquals("AR-7", EmployeeForm.of(new Form(Map.of("code", List.of(" ar-7 ")))).code());
    }

    @Test
    void newDepartmentReplacesTheChoice() {
        assertEquals("Cocina", new EmployeeForm("COC-12", "Sara", "Ramos", EmployeeForm.NEW_DEPARTMENT, "Cocina", "2027-01-04").toEmployee().department());
    }

    @Test
    void everyMissingFieldIsExplained() {
        assertEquals(Map.of("code", "Falta el código.", "firstName", "Falta el nombre.", "lastName", "Faltan los apellidos.", "department", "Falta el departamento.",
                "hiredOn", "Falta la fecha de alta."), new EmployeeForm("", "", "", EmployeeForm.NEW_DEPARTMENT, "", "").validate());
    }

    @Test
    void codeFollowsTheRuleOfTheBackend() {
        for (String code : List.of("-01", "01-", "año", "0 1", "123456789012345678901"))
            assertEquals(Set.of("code"), new EmployeeForm(code, "Sara", "Ramos", "Urgencias", "", "2027-01-04").validate().keySet(), code);
    }
}
