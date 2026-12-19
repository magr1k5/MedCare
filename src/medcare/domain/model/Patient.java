package medcare.domain.model;

import java.time.LocalDate;

public class Patient extends Person {

    private final String medicalCardNumber;

    public Patient(String medicalCardNumber, String lastName, String firstName,
                   String middleName, LocalDate birthDate, String phone) {
        super(lastName, firstName, middleName, birthDate, phone);
        this.medicalCardNumber = requireText(medicalCardNumber, "Номер медицинской карты");
    }


    public String getMedicalCardNumber() {
        return medicalCardNumber;
    }

    @Override
    public String getPersonTypeLabel() {
        return "Пациент";
    }
}
