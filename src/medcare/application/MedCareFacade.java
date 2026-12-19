package medcare.application;

import medcare.domain.exception.DuplicatePatientException;
import medcare.domain.exception.PatientNotFoundException;
import medcare.domain.exception.PlanException;
import medcare.domain.model.*;
import medcare.domain.policy.SequencePolicy;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

// Хранит данные во время работы программы и предоставляет операции для интерфейса.
public class MedCareFacade {
    private final List<Patient> patients = new ArrayList<>();
    private final List<Employee> employees = new ArrayList<>();
    private final List<TreatmentPlan> plans = new ArrayList<>();
    private int nextCardNumber = 1;

    public Patient registerPatient(String lastName, String firstName, String middleName,
                                   LocalDate birthDate, String phone) {
        for (Patient patient : patients) {
            if (patient.getLastName().equalsIgnoreCase(lastName.trim())
                    && patient.getFirstName().equalsIgnoreCase(firstName.trim())
                    && normalize(patient.getMiddleName()).equals(normalize(middleName))
                    && patient.getBirthDate().equals(birthDate)) {
                throw new DuplicatePatientException("Пациент уже есть в картотеке: " + patient.getFullName());
            }
        }
        String cardNumber = String.format(Locale.ROOT, "MC-%04d", nextCardNumber);
        Patient patient = new Patient(cardNumber, lastName, firstName, middleName, birthDate, phone);
        nextCardNumber++;
        patients.add(patient);
        return patient;
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    public List<Patient> getPatients() {
        return List.copyOf(patients);
    }

    public List<Patient> searchPatients(String query) {
        String text = normalize(query);
        return patients.stream()
                .filter(p -> normalize(p.getFullName()).contains(text)
                        || normalize(p.getMedicalCardNumber()).contains(text)
                        || normalize(p.getPhone()).contains(text))
                .toList();
    }

    private Patient getPatient(UUID id) {
        return patients.stream().filter(p -> p.getId().equals(id)).findFirst()
                .orElseThrow(() -> new PatientNotFoundException("Пациент не найден"));
    }

    public Patient updatePatientPhone(UUID id, String phone) {
        Patient patient = getPatient(id);
        patient.updatePhone(phone);
        return patient;
    }

    public Employee addEmployee(Employee employee) {
        employees.add(employee);
        return employee;
    }

    public List<Employee> getEmployees() {
        return List.copyOf(employees);
    }

    public TreatmentPlan createTreatmentPlan(UUID patientId, String title, SequencePolicy policy) {
        TreatmentPlan plan = new TreatmentPlan(getPatient(patientId), title, policy);
        plans.add(plan);
        return plan;
    }

    public List<TreatmentPlan> getPlansForPatient(UUID patientId) {
        return plans.stream().filter(p -> p.getPatient().getId().equals(patientId)).toList();
    }

    public List<TreatmentPlan> getAllTreatmentPlans() {
        return List.copyOf(plans);
    }

    public TreatmentPlan getTreatmentPlan(UUID id) {
        return plans.stream().filter(p -> p.getId().equals(id)).findFirst()
                .orElseThrow(() -> new PlanException("План лечения не найден"));
    }

    public void renamePlan(UUID planId, String title) {
        getTreatmentPlan(planId).rename(title);
    }

    public void addStep(UUID planId, PlanStep step) {
        getTreatmentPlan(planId).addStep(step);
    }

    public void updateStepDetails(UUID planId, UUID stepId, String title, String description) {
        getTreatmentPlan(planId).updateStepDetails(stepId, title, description);
    }

    public void removeStep(UUID planId, UUID stepId) {
        getTreatmentPlan(planId).removeStep(stepId);
    }

    public void moveStep(UUID planId, UUID stepId, int direction) {
        getTreatmentPlan(planId).moveStep(stepId, direction);
    }

    public void startStep(UUID planId, UUID stepId) {
        getTreatmentPlan(planId).startStep(stepId);
    }

    public void completeStep(UUID planId, UUID stepId, String resultNote) {
        getTreatmentPlan(planId).completeStep(stepId, resultNote);
    }

    public void rescheduleStep(UUID planId, UUID stepId, LocalDateTime dateTime) {
        getTreatmentPlan(planId).rescheduleStep(stepId, dateTime);
    }
}
