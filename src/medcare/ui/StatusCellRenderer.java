package medcare.ui;

import medcare.domain.enums.StepStatus;

import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;

/** Наглядная цветовая индикация статусов, согласованная с требованиями интерфейса. */
public class StatusCellRenderer extends DefaultTableCellRenderer {
    private static final long serialVersionUID = 1L;

    private static final Color PLANNED = new Color(238, 241, 245);
    private static final Color IN_PROGRESS = new Color(255, 242, 204);
    private static final Color COMPLETED = new Color(220, 240, 224);

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
                                                   boolean isSelected, boolean hasFocus,
                                                   int row, int column) {
        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        setHorizontalAlignment(CENTER);
        if (value instanceof StepStatus status) {
            setText(status.getDisplayName());
            if (!isSelected) {
                setBackground(colorFor(status));
                setForeground(new Color(45, 50, 58));
            }
        }
        return this;
    }

    private Color colorFor(StepStatus status) {
        return switch (status) {
            case PLANNED -> PLANNED;
            case IN_PROGRESS -> IN_PROGRESS;
            case COMPLETED -> COMPLETED;
        };
    }
}
