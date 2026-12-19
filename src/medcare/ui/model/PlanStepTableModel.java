package medcare.ui.model;

import medcare.domain.enums.StepStatus;
import medcare.domain.model.PlanStep;

import javax.swing.table.AbstractTableModel;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("serial")
public class PlanStepTableModel extends AbstractTableModel {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private final String[] columns = {"№", "Наименование этапа", "Тип", "Запланировано", "Исполнитель", "Статус"};
    private List<PlanStep> steps = new ArrayList<>();

    public void setSteps(List<PlanStep> steps) {
        this.steps = new ArrayList<>(steps);
        fireTableDataChanged();
    }

    public PlanStep getStepAt(int row) {
        return steps.get(row);
    }

    @Override
    public int getRowCount() {
        return steps.size();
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
    public Class<?> getColumnClass(int columnIndex) {
        return columnIndex == 5 ? StepStatus.class : Object.class;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        PlanStep step = steps.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> rowIndex + 1;
            case 1 -> step.getTitle();
            case 2 -> step.getTypeLabel();
            case 3 -> step.getPlannedAt().format(DATE_TIME_FORMAT);
            case 4 -> step.getResponsibleEmployee().getFullName();
            case 5 -> step.getStatus();
            default -> "";
        };
    }
}
