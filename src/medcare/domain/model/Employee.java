package medcare.domain.model;

import java.time.LocalDate;

public abstract class Employee extends Person {

    private final String employeeNumber;
    private final String department;

    protected Employee(String employeeNumber, String department,
                       String lastName, String firstName, String middleName,
                       LocalDate birthDate, String phone) {
        super(lastName, firstName, middleName, birthDate, phone);
        this.employeeNumber = requireText(employeeNumber, "Табельный номер");
        this.department = requireText(department, "Подразделение");
    }

    public String getEmployeeNumber() {
        return employeeNumber;
    }

    public String getDepartment() {
        return department;
    }

    public abstract boolean canPerform(PlanStep step);
}
