package medcare.ui;

import medcare.application.MedCareFacade;
import medcare.domain.enums.StepStatus;
import medcare.domain.model.Employee;
import medcare.domain.model.Patient;
import medcare.domain.model.PlanStep;
import medcare.domain.model.TreatmentPlan;
import medcare.ui.dialog.PlanStepDialog;
import medcare.ui.dialog.TreatmentPlanDialog;
import medcare.ui.model.PlanStepTableModel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.TableColumn;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

/** Экран управления планами конкретного пациента. Бизнес-операции выполняются через Facade. */
@SuppressWarnings({"serial", "this-escape"})
public class PlanManagementPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final MedCareFacade facade;
    private final JComboBox<TreatmentPlan> planSelector = new JComboBox<>();
    private final PlanStepTableModel stepModel = new PlanStepTableModel();
    private final JTable stepTable = new JTable(stepModel);
    private final JLabel summaryLabel = new JLabel("Выберите план лечения");
    private final JButton renamePlanButton = new JButton("Изменить название плана");
    private final JButton addStepButton = new JButton("Добавить этап");
    private final JButton editStepButton = new JButton("Изменить этап");
    private final JButton startButton = new JButton("Начать");
    private final JButton completeButton = new JButton("Завершить");
    private final JButton rescheduleButton = new JButton("Перенести");
    private final JButton removeButton = new JButton("Удалить");
    private final JButton upButton = new JButton("↑ Вверх");
    private final JButton downButton = new JButton("↓ Вниз");

    private Patient patient;
    private TreatmentPlan selectedPlan;

    public PlanManagementPanel(MedCareFacade facade) {
        this.facade = facade;
        buildUi();
        wireEvents();
        updateControls();
    }

    private void buildUi() {
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel planBar = new JPanel(new BorderLayout(8, 3));
        JPanel selectorPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));
        selectorPanel.add(new JLabel("План лечения:"));
        planSelector.setPreferredSize(new java.awt.Dimension(330, 30));
        planSelector.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> list, Object value,
                                                                    int index, boolean isSelected,
                                                                    boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof TreatmentPlan plan) {
                    setText(plan.getTitle() + "  ·  " + plan.getSequencePolicy().getPolicyName());
                }
                return this;
            }
        });
        selectorPanel.add(planSelector);
        JButton createPlanButton = new JButton("Создать план");
        selectorPanel.add(createPlanButton);
        selectorPanel.add(renamePlanButton);
        planBar.add(selectorPanel, BorderLayout.NORTH);
        summaryLabel.setHorizontalAlignment(SwingConstants.LEFT);
        summaryLabel.setForeground(new java.awt.Color(76, 86, 98));
        summaryLabel.setBorder(new EmptyBorder(0, 10, 4, 4));
        planBar.add(summaryLabel, BorderLayout.SOUTH);
        add(planBar, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        JPanel stepsPanel = new JPanel(new BorderLayout(8, 8));
        stepTable.setRowHeight(28);
        stepTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        stepTable.setFillsViewportHeight(true);
        stepTable.getTableHeader().setReorderingAllowed(false);
        TableColumn statusColumn = stepTable.getColumnModel().getColumn(5);
        statusColumn.setCellRenderer(new StatusCellRenderer());
        stepTable.getColumnModel().getColumn(0).setPreferredWidth(42);
        stepTable.getColumnModel().getColumn(1).setPreferredWidth(230);
        stepTable.getColumnModel().getColumn(2).setPreferredWidth(155);
        stepTable.getColumnModel().getColumn(3).setPreferredWidth(135);
        stepTable.getColumnModel().getColumn(4).setPreferredWidth(190);
        stepTable.getColumnModel().getColumn(5).setPreferredWidth(110);
        stepsPanel.add(new JScrollPane(stepTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new java.awt.GridLayout(2, 1, 0, 2));
        JPanel primaryActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        JPanel secondaryActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        addStepButton.setToolTipText("Добавить приём, процедуру или исследование");
        primaryActions.add(addStepButton);
        primaryActions.add(editStepButton);
        primaryActions.add(upButton);
        primaryActions.add(downButton);
        primaryActions.add(startButton);
        primaryActions.add(completeButton);
        secondaryActions.add(rescheduleButton);
        secondaryActions.add(removeButton);
        actions.add(primaryActions);
        actions.add(secondaryActions);
        stepsPanel.add(actions, BorderLayout.SOUTH);
        tabs.addTab("Этапы лечения", stepsPanel);

        add(tabs, BorderLayout.CENTER);

        createPlanButton.addActionListener(event -> createPlan());
        renamePlanButton.addActionListener(event -> renamePlan());
    }

    private void wireEvents() {
        planSelector.addActionListener(event -> {
            Object selected = planSelector.getSelectedItem();
            selectedPlan = selected instanceof TreatmentPlan plan ? plan : null;
            refreshSelectedPlan();
        });
        stepTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                updateControls();
            }
        });
        addStepButton.addActionListener(event -> addStep());
        editStepButton.addActionListener(event -> editStep());
        startButton.addActionListener(event -> runStepAction("Не удалось начать этап", () -> {
            PlanStep step = getSelectedStep();
            facade.startStep(selectedPlan.getId(), step.getId());
        }));
        completeButton.addActionListener(event -> completeStep());
        rescheduleButton.addActionListener(event -> rescheduleStep());
        removeButton.addActionListener(event -> removeStep());
        upButton.addActionListener(event -> moveStep(-1));
        downButton.addActionListener(event -> moveStep(1));
    }

    public void setPatient(Patient patient) {
        this.patient = patient;
        UUID previousPlanId = selectedPlan == null ? null : selectedPlan.getId();
        List<TreatmentPlan> plans = patient == null
                ? List.of() : facade.getPlansForPatient(patient.getId());
        planSelector.removeAllItems();
        for (TreatmentPlan plan : plans) {
            planSelector.addItem(plan);
        }

        if (previousPlanId != null) {
            for (int i = 0; i < planSelector.getItemCount(); i++) {
                if (planSelector.getItemAt(i).getId().equals(previousPlanId)) {
                    planSelector.setSelectedIndex(i);
                    return;
                }
            }
        }
        if (planSelector.getItemCount() > 0) {
            planSelector.setSelectedIndex(0);
        } else {
            selectedPlan = null;
            refreshSelectedPlan();
        }
    }

    public void selectPlan(UUID planId) {
        for (int i = 0; i < planSelector.getItemCount(); i++) {
            if (planSelector.getItemAt(i).getId().equals(planId)) {
                planSelector.setSelectedIndex(i);
                return;
            }
        }
    }

    private void createPlan() {
        if (patient == null) {
            return;
        }
        TreatmentPlanDialog.PlanData data = TreatmentPlanDialog.showCreateDialog(this);
        if (data == null) {
            return;
        }
        try {
            TreatmentPlan plan = facade.createTreatmentPlan(patient.getId(), data.title(), data.policy());
            setPatient(patient);
            selectPlan(plan.getId());
        } catch (RuntimeException exception) {
            showError("Не удалось создать план", exception);
        }
    }

    private void renamePlan() {
        if (selectedPlan == null) {
            return;
        }
        String newTitle = TreatmentPlanDialog.showRenameDialog(this, selectedPlan);
        if (newTitle == null) {
            return;
        }
        try {
            facade.renamePlan(selectedPlan.getId(), newTitle);
            refreshPlanSelector(selectedPlan.getId());
        } catch (RuntimeException exception) {
            showError("Не удалось изменить план", exception);
        }
    }

    private void editStep() {
        PlanStep step = getSelectedStepOrWarn();
        if (step == null || selectedPlan == null) {
            return;
        }
        PlanStepDialog.StepDetails details =
                PlanStepDialog.showEditDetailsDialog(this, step);
        if (details == null) {
            return;
        }
        runStepAction("Не удалось изменить этап", () -> facade.updateStepDetails(
                selectedPlan.getId(), step.getId(), details.title(), details.description()));
    }

    private void refreshPlanSelector(UUID preferredPlanId) {
        List<TreatmentPlan> plans = facade.getPlansForPatient(patient.getId());
        planSelector.removeAllItems();
        for (TreatmentPlan plan : plans) {
            planSelector.addItem(plan);
        }
        for (int i = 0; i < planSelector.getItemCount(); i++) {
            if (planSelector.getItemAt(i).getId().equals(preferredPlanId)) {
                planSelector.setSelectedIndex(i);
                return;
            }
        }
    }

    private void addStep() {
        if (selectedPlan == null) {
            return;
        }
        List<Employee> employees = facade.getEmployees();
        PlanStep step = PlanStepDialog.showCreateDialog(this, employees);
        if (step == null) {
            return;
        }
        runStepAction("Не удалось добавить этап", () -> facade.addStep(selectedPlan.getId(), step));
    }

    private void completeStep() {
        PlanStep step = getSelectedStepOrWarn();
        if (step == null || selectedPlan == null) {
            return;
        }
        JTextArea note = new JTextArea(5, 34);
        note.setLineWrap(true);
        note.setWrapStyleWord(true);
        int result = JOptionPane.showConfirmDialog(this, new JScrollPane(note),
                "Результат выполнения: " + step.getTitle(), JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }
        if (note.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Для завершения этапа необходимо указать результат.",
                    "Не указан результат", JOptionPane.WARNING_MESSAGE);
            return;
        }
        runStepAction("Не удалось завершить этап", () ->
                facade.completeStep(selectedPlan.getId(), step.getId(), note.getText()));
    }

    private void rescheduleStep() {
        PlanStep step = getSelectedStepOrWarn();
        if (step == null || selectedPlan == null) {
            return;
        }
        String initial = step.getPlannedAt().format(DATE_TIME_FORMAT);
        String value = JOptionPane.showInputDialog(this,
                "Новая дата и время (дд.мм.гггг чч:мм):", initial);
        if (value == null) {
            return;
        }
        try {
            LocalDateTime newDateTime = LocalDateTime.parse(value.trim(), DATE_TIME_FORMAT);
            facade.rescheduleStep(selectedPlan.getId(), step.getId(), newDateTime);
            refreshSelectedPlan();
        } catch (RuntimeException exception) {
            showError("Не удалось перенести этап", exception);
        }
    }

    private void removeStep() {
        PlanStep step = getSelectedStepOrWarn();
        if (step == null || selectedPlan == null) {
            return;
        }
        int result = JOptionPane.showConfirmDialog(this,
                "Удалить запланированный этап «" + step.getTitle() + "»?",
                "Подтверждение удаления", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (result == JOptionPane.YES_OPTION) {
            runStepAction("Не удалось удалить этап", () ->
                    facade.removeStep(selectedPlan.getId(), step.getId()));
        }
    }

    private void moveStep(int direction) {
        PlanStep step = getSelectedStepOrWarn();
        if (step == null || selectedPlan == null) {
            return;
        }
        runStepAction("Не удалось изменить порядок этапов", () ->
                facade.moveStep(selectedPlan.getId(), step.getId(), direction));
    }

    private void runStepAction(String title, Runnable action) {
        if (selectedPlan == null) {
            return;
        }
        try {
            action.run();
            refreshSelectedPlan();
        } catch (RuntimeException exception) {
            showError(title, exception);
        }
    }

    private void refreshSelectedPlan() {
        if (selectedPlan == null) {
            stepModel.setSteps(List.of());
            summaryLabel.setText("План не выбран");
            summaryLabel.setToolTipText(null);
        } else {
            selectedPlan = facade.getTreatmentPlan(selectedPlan.getId());
            stepModel.setSteps(selectedPlan.getSteps());
            summaryLabel.setText(buildSummary(selectedPlan));
            summaryLabel.setToolTipText(buildSummary(selectedPlan));
        }
        updateControls();
    }

    private String buildSummary(TreatmentPlan plan) {
        long completed = plan.getStatusSummary().get(StepStatus.COMPLETED);
        String currentStep = plan.currentStep()
                .map(step -> step.getTitle() + " (" + step.getStatus().getDisplayName() + ")")
                .orElse("Все этапы завершены");
        return "Текущий этап: " + currentStep
                + "   |   Выполнено: " + completed + " из " + plan.getSteps().size();
    }

    private PlanStep getSelectedStep() {
        int row = stepTable.getSelectedRow();
        return row < 0 ? null : stepModel.getStepAt(row);
    }

    private PlanStep getSelectedStepOrWarn() {
        PlanStep step = getSelectedStep();
        if (step == null) {
            JOptionPane.showMessageDialog(this, "Сначала выберите этап в таблице.",
                    "Этап не выбран", JOptionPane.INFORMATION_MESSAGE);
        }
        return step;
    }

    private void updateControls() {
        PlanStep step = getSelectedStep();
        boolean hasPlan = selectedPlan != null;
        addStepButton.setEnabled(hasPlan);
        renamePlanButton.setEnabled(hasPlan);
        boolean selected = hasPlan && step != null;
        editStepButton.setEnabled(selected && step.getStatus() == StepStatus.PLANNED);
        startButton.setEnabled(selected && step.getStatus() == StepStatus.PLANNED);
        completeButton.setEnabled(selected && step.getStatus() == StepStatus.IN_PROGRESS);
        rescheduleButton.setEnabled(selected && step.getStatus() == StepStatus.PLANNED);
        removeButton.setEnabled(selected && step.getStatus() == StepStatus.PLANNED);
        if (selected) {
            int row = stepTable.getSelectedRow();
            upButton.setEnabled(row > 0 && step.getStatus() == StepStatus.PLANNED
                    && stepModel.getStepAt(row - 1).getStatus() == StepStatus.PLANNED);
            downButton.setEnabled(row < stepModel.getRowCount() - 1
                    && step.getStatus() == StepStatus.PLANNED
                    && stepModel.getStepAt(row + 1).getStatus() == StepStatus.PLANNED);
        } else {
            upButton.setEnabled(false);
            downButton.setEnabled(false);
        }
    }

    private void showError(String title, RuntimeException exception) {
        JOptionPane.showMessageDialog(this, exception.getMessage(), title,
                JOptionPane.WARNING_MESSAGE);
    }
}
