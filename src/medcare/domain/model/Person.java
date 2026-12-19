package medcare.domain.model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/** Общая абстракция человека в системе MedCare. */
public abstract class Person {

    private final UUID id;
    private String lastName;
    private String firstName;
    private String middleName;
    private final LocalDate birthDate;
    private String phone;

    protected Person(String lastName, String firstName, String middleName,
                     LocalDate birthDate, String phone) {
        this.id = java.util.UUID.randomUUID();
        this.lastName = requireText(lastName, "Фамилия");
        this.firstName = requireText(firstName, "Имя");
        this.middleName = normalizeOptional(middleName);
        this.birthDate = Objects.requireNonNull(birthDate, "Дата рождения не задана");
        if (birthDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Дата рождения не может быть в будущем");
        }
        this.phone = normalizeOptional(phone);
    }

    public UUID getId() {
        return id;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getMiddleName() {
        return middleName;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public String getPhone() {
        return phone;
    }


    public void updatePhone(String phone) {
        this.phone = normalizeOptional(phone);
    }

    public String getFullName() {
        if (middleName == null) {
            return lastName + " " + firstName;
        }
        return lastName + " " + firstName + " " + middleName;
    }

    public abstract String getPersonTypeLabel();

    protected static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " обязательно(а) для заполнения");
        }
        return value.trim();
    }

    private static String normalizeOptional(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    @Override
    public final boolean equals(Object other) {
        if (this == other) return true;
        if (other == null || getClass() != other.getClass()) return false;
        Person person = (Person) other;
        return id.equals(person.id);
    }

    @Override
    public final int hashCode() {
        return Objects.hash(getClass(), id);
    }

    @Override
    public String toString() {
        return getFullName();
    }
}
