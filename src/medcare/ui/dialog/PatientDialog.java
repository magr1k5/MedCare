package medcare.ui.dialog;

import javax.swing.*;
import java.awt.Component;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public final class PatientDialog {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private PatientDialog() {
    }

    public static PatientData showCreateDialog(Component parent) {
        JTextField lastName = new JTextField(22);
        JTextField firstName = new JTextField(22);
        JTextField middleName = new JTextField(22);
        JTextField birthDate = new JTextField("01.01.1990", 22);
        JTextField phone = new JTextField(22);

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Фамилия *"));
        panel.add(lastName);
        panel.add(new JLabel("Имя *"));
        panel.add(firstName);
        panel.add(new JLabel("Отчество"));
        panel.add(middleName);
        panel.add(new JLabel("Дата рождения * (дд.мм.гггг)"));
        panel.add(birthDate);
        panel.add(new JLabel("Телефон"));
        panel.add(phone);

        while (true) {
            int result = JOptionPane.showConfirmDialog(parent, panel,
                    "Регистрация нового пациента", JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) {
                return null;
            }

            try {
                if (lastName.getText().isBlank() || firstName.getText().isBlank()) {
                    throw new IllegalArgumentException("Заполните фамилию и имя пациента.");
                }
                LocalDate parsedDate = LocalDate.parse(birthDate.getText().trim(), DATE_FORMAT);
                return new PatientData(lastName.getText().trim(), firstName.getText().trim(),
                        middleName.getText().trim(), parsedDate, phone.getText().trim());
            } catch (DateTimeParseException exception) {
                JOptionPane.showMessageDialog(parent,
                        "Введите дату рождения в формате дд.мм.гггг.",
                        "Проверьте дату", JOptionPane.WARNING_MESSAGE);
            } catch (IllegalArgumentException exception) {
                JOptionPane.showMessageDialog(parent, exception.getMessage(),
                        "Не заполнены обязательные поля", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    public record PatientData(String lastName, String firstName, String middleName,
                              LocalDate birthDate, String phone) {
    }
}
