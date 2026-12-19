package medcare.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class ConsultationStep extends PlanStep {

    private final String consultationPurpose;
    private final Doctor doctor;

    public ConsultationStep(String title, String description, String consultationPurpose,
                            LocalDateTime plannedAt, Doctor doctor) {
        super(title, description, plannedAt, doctor);
        this.consultationPurpose = requireText(consultationPurpose, "Цель приёма");
        this.doctor = Objects.requireNonNull(doctor, "Врач не задан");
    }

    public String getConsultationPurpose() {
        return consultationPurpose;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    @Override
    public String getTypeLabel() {
        return "Приём врача";
    }

}
