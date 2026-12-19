package medcare.domain.model;

import java.time.LocalDate;

public class Doctor extends Employee {

    private final String specialization;

    public Doctor(String employeeNumber, String department, String specialization,
                  String lastName, String firstName, String middleName,
                  LocalDate birthDate, String phone) {
        super(employeeNumber, department, lastName, firstName, middleName, birthDate, phone);
        this.specialization = requireText(specialization, "Специальность врача");
    }

    public String getSpecialization() {
        return specialization;
    }

    @Override
    public boolean canPerform(PlanStep step) {
        return step instanceof ConsultationStep || step instanceof ProcedureStep;
    }

    @Override
    public String getPersonTypeLabel() {
        return "Врач";
    }
}
