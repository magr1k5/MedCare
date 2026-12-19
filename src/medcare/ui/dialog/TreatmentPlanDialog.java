package medcare.ui.dialog;

import medcare.domain.policy.FlexibleSequencePolicy;
import medcare.domain.policy.SequencePolicy;
import medcare.domain.policy.StrictSequencePolicy;
import medcare.domain.model.TreatmentPlan;

import javax.swing.*;
import java.awt.Component;
import java.awt.GridLayout;

public final class TreatmentPlanDialog {
    private TreatmentPlanDialog() {
    }

    public static PlanData showCreateDialog(Component parent) {
        JTextField title = new JTextField("Первичное обследование", 24);
        JComboBox<String> policy = new JComboBox<>(new String[]{
                "Строгая последовательность", "Гибкая последовательность"});

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Название плана *"));
        panel.add(title);
        panel.add(new JLabel("Правило выполнения этапов"));
        panel.add(policy);

        while (true) {
            int result = JOptionPane.showConfirmDialog(parent, panel,
                    "Создание плана лечения", JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) {
                return null;
            }
            if (title.getText().isBlank()) {
                JOptionPane.showMessageDialog(parent, "Введите название плана.",
                        "Проверьте данные", JOptionPane.WARNING_MESSAGE);
                continue;
            }
            SequencePolicy sequencePolicy = policy.getSelectedIndex() == 0
                    ? new StrictSequencePolicy() : new FlexibleSequencePolicy();
            return new PlanData(title.getText().trim(), sequencePolicy);
        }
    }


    public static String showRenameDialog(Component parent, TreatmentPlan plan) {
        JTextField title = new JTextField(plan.getTitle(), 24);
        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Название плана *"));
        panel.add(title);

        while (true) {
            int result = JOptionPane.showConfirmDialog(parent, panel,
                    "Изменение плана лечения", JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) {
                return null;
            }
            if (title.getText().isBlank()) {
                JOptionPane.showMessageDialog(parent, "Введите название плана.",
                        "Проверьте данные", JOptionPane.WARNING_MESSAGE);
                continue;
            }
            return title.getText().trim();
        }
    }

    public record PlanData(String title, SequencePolicy policy) {
    }
}
