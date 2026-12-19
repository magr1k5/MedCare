package medcare.domain.model;

import java.time.LocalDate;

/** Сотрудник, который организует маршруты лечения, но не выполняет медпроцедуры. */
public class MedicalCoordinator extends Employee {

    public MedicalCoordinator(String employeeNumber, String department,
                              String lastName, String firstName, String middleName,
                              LocalDate birthDate, String phone) {
        super(employeeNumber, department, lastName, firstName, middleName, birthDate, phone);
    }

    @Override
    public boolean canPerform(PlanStep step) {
        return false;
    }

    @Override
    public String getPersonTypeLabel() {
        return "Медицинский координатор";
    }
}
