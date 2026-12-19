package medcare.ui.model;

import medcare.domain.model.Patient;

import javax.swing.table.AbstractTableModel;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("serial")
public class PatientTableModel extends AbstractTableModel {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private final String[] columns = {"№ карты", "ФИО пациента", "Дата рождения", "Телефон"};
    private List<Patient> patients = new ArrayList<>();

    public void setPatients(List<Patient> patients) {
        this.patients = new ArrayList<>(patients);
        fireTableDataChanged();
    }

    public Patient getPatientAt(int row) {
        return patients.get(row);
    }

    @Override
    public int getRowCount() {
        return patients.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Patient patient = patients.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> patient.getMedicalCardNumber();
            case 1 -> patient.getFullName();
            case 2 -> patient.getBirthDate().format(DATE_FORMAT);
            case 3 -> patient.getPhone() == null ? "—" : patient.getPhone();
            default -> "";
        };
    }
}
