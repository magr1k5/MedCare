package medcare.domain.model;

import java.time.LocalDate;

public class Nurse extends Employee {

    private final String qualification;

    public Nurse(String employeeNumber, String department, String qualification,
                 String lastName, String firstName, String middleName,
                 LocalDate birthDate, String phone) {
        super(employeeNumber, department, lastName, firstName, middleName, birthDate, phone);
        this.qualification = requireText(qualification, "Квалификация медсестры");
    }

    public String getQualification() {
        return qualification;
    }

    @Override
    public boolean canPerform(PlanStep step) {
        return step instanceof ProcedureStep || step instanceof LabTestStep;
    }

    @Override
    public String getPersonTypeLabel() {
        return "Медицинская сестра";
    }
}
