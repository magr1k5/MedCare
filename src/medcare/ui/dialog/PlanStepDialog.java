package medcare.ui.dialog;

import medcare.domain.model.ConsultationStep;
import medcare.domain.model.Doctor;
import medcare.domain.model.Employee;
import medcare.domain.model.LabTestStep;
import medcare.domain.model.Nurse;
import medcare.domain.model.PlanStep;
import medcare.domain.model.ProcedureStep;

import javax.swing.*;
import java.awt.Component;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public final class PlanStepDialog {
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private static final String CONSULTATION = "Приём врача";
    private static final String PROCEDURE = "Процедура";
    private static final String LAB = "Лабораторное исследование";

    private PlanStepDialog() {
    }

    public static PlanStep showCreateDialog(Component parent, List<Employee> employees) {
        JComboBox<String> type = new JComboBox<>(new String[]{CONSULTATION, PROCEDURE, LAB});
        JTextField title = new JTextField(24);
        JTextField description = new JTextField(24);
        JTextField plannedAt = new JTextField(LocalDateTime.now().withSecond(0).withNano(0)
                .plusHours(1).format(DATE_TIME_FORMAT), 24);
        JLabel extraLabel = new JLabel("Цель приёма *");
        JTextField extra = new JTextField(24);
        JComboBox<Employee> responsible = new JComboBox<>();
        responsible.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected,
                                                          boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Employee employee) {
                    setText(employee.getFullName() + " — " + employee.getPersonTypeLabel());
                }
                return this;
            }
        });

        type.addActionListener(event -> {
            String selectedType = (String) type.getSelectedItem();
            if (CONSULTATION.equals(selectedType)) {
                extraLabel.setText("Цель приёма *");
                extra.setText("Первичная консультация");
            } else if (PROCEDURE.equals(selectedType)) {
                extraLabel.setText("Кабинет *");
                extra.setText("Кабинет 104");
            } else {
                extraLabel.setText("Тип биоматериала *");
                extra.setText("Венозная кровь");
            }
            reloadEmployees(responsible, employees, selectedType);
        });
        reloadEmployees(responsible, employees, CONSULTATION);

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Тип этапа"));
        panel.add(type);
        panel.add(new JLabel("Название этапа *"));
        panel.add(title);
        panel.add(new JLabel("Описание"));
        panel.add(description);
        panel.add(new JLabel("Дата и время (дд.мм.гггг чч:мм) *"));
        panel.add(plannedAt);
        panel.add(extraLabel);
        panel.add(extra);
        panel.add(new JLabel("Ответственный сотрудник *"));
        panel.add(responsible);

        while (true) {
            int result = JOptionPane.showConfirmDialog(parent, panel,
                    "Добавление этапа лечения", JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) {
                return null;
            }

            try {
                if (title.getText().isBlank()) {
                    throw new IllegalArgumentException("Введите название этапа.");
                }
                LocalDateTime dateTime = LocalDateTime.parse(plannedAt.getText().trim(), DATE_TIME_FORMAT);
                Employee employee = (Employee) responsible.getSelectedItem();
                if (employee == null) {
                    throw new IllegalArgumentException("Нет подходящего сотрудника. Добавьте сотрудника нужной категории.");
                }
                String selectedType = (String) type.getSelectedItem();
                String extraValue = extra.getText().trim();
                if (extraValue.isBlank()) {
                    throw new IllegalArgumentException("Заполните поле «" + extraLabel.getText().replace(" *", "") + "».");
                }

                if (CONSULTATION.equals(selectedType)) {
                    return new ConsultationStep(title.getText().trim(), description.getText().trim(),
                            extraValue, dateTime, (Doctor) employee);
                }

                if (PROCEDURE.equals(selectedType)) {
                    return new ProcedureStep(title.getText().trim(), description.getText().trim(),
                            extraValue, dateTime, employee);
                }
                return new LabTestStep(title.getText().trim(), description.getText().trim(),
                        extraValue, dateTime, employee);
            } catch (DateTimeParseException exception) {
                showError(parent, "Введите дату и время в формате дд.мм.гггг чч:мм.");
            } catch (IllegalArgumentException exception) {
                showError(parent, exception.getMessage());
            }
        }
    }


    public static StepDetails showEditDetailsDialog(Component parent, PlanStep step) {
        JTextField title = new JTextField(step.getTitle(), 24);
        JTextField description = new JTextField(step.getDescription(), 24);
        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Название этапа *"));
        panel.add(title);
        panel.add(new JLabel("Описание"));
        panel.add(description);

        while (true) {
            int result = JOptionPane.showConfirmDialog(parent, panel,
                    "Изменение этапа лечения", JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) {
                return null;
            }
            if (title.getText().isBlank()) {
                showError(parent, "Название этапа обязательно.");
                continue;
            }
            return new StepDetails(title.getText().trim(), description.getText().trim());
        }
    }

    public record StepDetails(String title, String description) {
    }

    private static void reloadEmployees(JComboBox<Employee> combo,
                                        List<Employee> employees, String type) {
        combo.removeAllItems();
        for (Employee employee : employees) {
            boolean suitable;
            if (CONSULTATION.equals(type)) {
                suitable = employee instanceof Doctor;
            } else if (PROCEDURE.equals(type)) {
                suitable = employee instanceof Doctor || employee instanceof Nurse;
            } else {
                suitable = employee instanceof Nurse;
            }
            if (suitable) {
                combo.addItem(employee);
            }
        }
    }

    private static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Проверьте данные этапа",
                JOptionPane.WARNING_MESSAGE);
    }
}
