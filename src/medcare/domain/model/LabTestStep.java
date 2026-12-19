package medcare.domain.model;

import java.time.LocalDateTime;

public class LabTestStep extends PlanStep {

    private final String sampleType;

    public LabTestStep(String title, String description, String sampleType,
                       LocalDateTime plannedAt, Employee responsibleEmployee) {
        super(title, description, plannedAt, responsibleEmployee);
        this.sampleType = requireText(sampleType, "Тип биоматериала");
    }

    public String getSampleType() {
        return sampleType;
    }

    @Override
    public String getTypeLabel() {
        return "Лабораторное исследование";
    }

}
