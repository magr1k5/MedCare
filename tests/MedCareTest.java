import medcare.application.MedCareBootstrap;
import medcare.application.MedCareFacade;
import medcare.domain.enums.StepStatus;
import medcare.domain.exception.PlanException;
import medcare.domain.model.*;
import medcare.domain.policy.StrictSequencePolicy;
import medcare.domain.policy.FlexibleSequencePolicy;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class MedCareTest {
    public static void main(String[] args) {
        MedCareFacade app = MedCareBootstrap.createApplication();
        Patient patient = app.registerPatient("Тестов", "Иван", "", LocalDate.of(2000, 1, 1), "");
        Doctor doctor = (Doctor) app.getEmployees().get(0);
        TreatmentPlan plan = app.createTreatmentPlan(patient.getId(), "Проверка", new StrictSequencePolicy());
        PlanStep first = new ConsultationStep("Приём", "", "Осмотр", LocalDateTime.now(), doctor);
        PlanStep second = new ConsultationStep("Повторный приём", "", "Контроль", LocalDateTime.now(), doctor);
        app.addStep(plan.getId(), first);
        app.addStep(plan.getId(), second);
        try {
            app.startStep(plan.getId(), second.getId());
            throw new AssertionError("Нарушение порядка должно быть отклонено");
        } catch (PlanException expected) {
            System.out.println("Порядок проверен");
        }
        app.startStep(plan.getId(), first.getId());
        app.completeStep(plan.getId(), first.getId(), "Осмотр выполнен");
        if (first.getStatus() != StepStatus.COMPLETED) throw new AssertionError();
        app.rescheduleStep(plan.getId(), second.getId(), LocalDateTime.now().plusDays(1));
        app.startStep(plan.getId(), second.getId());
        app.completeStep(plan.getId(), second.getId(), "Контроль выполнен");
        TreatmentPlan flexible = app.createTreatmentPlan(patient.getId(), "Гибкий план", new FlexibleSequencePolicy());
        PlanStep a = new ConsultationStep("A", "", "Осмотр", LocalDateTime.now(), doctor);
        PlanStep b = new ConsultationStep("B", "", "Осмотр", LocalDateTime.now(), doctor);
        app.addStep(flexible.getId(), a);
        app.addStep(flexible.getId(), b);
        app.startStep(flexible.getId(), b.getId());
        if (b.getStatus() != StepStatus.IN_PROGRESS) throw new AssertionError();
        System.out.println("Проверки пройдены");
    }
}
