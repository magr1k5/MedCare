package medcare.application;

import medcare.domain.model.ConsultationStep;
import medcare.domain.model.Doctor;
import medcare.domain.model.LabTestStep;
import medcare.domain.model.MedicalCoordinator;
import medcare.domain.model.Nurse;
import medcare.domain.model.Patient;
import medcare.domain.model.ProcedureStep;
import medcare.domain.policy.StrictSequencePolicy;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Создаёт объекты приложения и связывает их зависимости. */
public final class MedCareBootstrap {
    private MedCareBootstrap() {
    }

    public static MedCareFacade createApplication() {
        MedCareFacade facade = new MedCareFacade();
        addDemonstrationData(facade);
        return facade;
    }

    private static void addDemonstrationData(MedCareFacade facade) {
        Doctor doctor = new Doctor(
                "DOC-01", "Поликлиника", "Терапевт",
                "Петров", "Алексей", "Сергеевич",
                LocalDate.of(1980, 3, 10), "+7 900 000-00-02");
        Nurse nurse = new Nurse(
                "NUR-01", "Процедурный кабинет", "Медицинская сестра",
                "Сидорова", "Анна", "Игоревна",
                LocalDate.of(1987, 7, 22), "+7 900 000-00-03");
        MedicalCoordinator coordinator = new MedicalCoordinator(
                "COORD-01", "Координация лечения",
                "Орлова", "Елена", "Викторовна",
                LocalDate.of(1985, 5, 14), "+7 900 000-00-04");
        facade.addEmployee(doctor);
        facade.addEmployee(nurse);
        facade.addEmployee(coordinator);

        Patient patient = facade.registerPatient("Иванов", "Иван", "Иванович",
                LocalDate.of(1995, 4, 12), "+7 900 000-00-01");
        Patient secondPatient = facade.registerPatient("Смирнова", "Мария", "Олеговна",
                LocalDate.of(1988, 9, 3), "+7 900 000-00-05");

        LocalDateTime baseTime = LocalDateTime.now().withSecond(0).withNano(0).plusHours(1);
        var plan = facade.createTreatmentPlan(patient.getId(), "Первичное обследование",
                new StrictSequencePolicy());
        facade.addStep(plan.getId(), new ConsultationStep(
                "Первичный приём терапевта", "Осмотр и сбор жалоб пациента",
                "Первичная консультация", baseTime, doctor));
        facade.addStep(plan.getId(), new ProcedureStep(
                "ЭКГ", "Регистрация электрокардиограммы", "Кабинет 104",
                baseTime.plusHours(1), nurse));
        facade.addStep(plan.getId(), new LabTestStep(
                "Общий анализ крови", "Забор биоматериала",
                "Венозная кровь", baseTime.plusHours(2), nurse));

        var secondPlan = facade.createTreatmentPlan(secondPatient.getId(), "Контрольный осмотр",
                new StrictSequencePolicy());
        facade.addStep(secondPlan.getId(), new ConsultationStep(
                "Повторный приём терапевта", "Контроль самочувствия",
                "Повторная консультация", baseTime.plusHours(3), doctor));
    }
}

