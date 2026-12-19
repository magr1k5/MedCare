package medcare.ui;

import medcare.application.MedCareFacade;
import medcare.domain.model.Patient;
import medcare.domain.model.TreatmentPlan;
import medcare.ui.dialog.PatientDialog;
import medcare.ui.model.PatientTableModel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.UUID;

/** Экран регистратуры: поиск, регистрация и открытие карточки пациента. */
@SuppressWarnings({"serial", "this-escape"})
public class PatientRegistryPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final MedCareFacade facade;
    private final PatientTableModel patientModel = new PatientTableModel();
    private final JTable patientTable = new JTable(patientModel);
    private final JTextField searchField = new JTextField(26);
    private final JLabel countLabel = new JLabel("0 пациентов");
    private final JLabel fullNameValue = valueLabel();
    private final JLabel cardNumberValue = valueLabel();
    private final JLabel birthDateValue = valueLabel();
    private final JLabel phoneValue = valueLabel();
    private final JLabel plansCountValue = valueLabel();
    private final JButton editPhoneButton = new JButton("Изменить телефон");
    private final PlanManagementPanel planManagementPanel;
    private final JTabbedPane detailTabs = new JTabbedPane();

    private Patient selectedPatient;

    public PatientRegistryPanel(MedCareFacade facade) {
        this.facade = facade;
        this.planManagementPanel = new PlanManagementPanel(facade);
        buildUi();
        wireEvents();
        refreshPatients(null);
    }

    private void buildUi() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        searchPanel.add(new JLabel("Поиск пациента:"));
        searchField.setToolTipText("Поиск по ФИО, номеру медицинской карты или телефону");
        searchPanel.add(searchField);
        JButton clearButton = new JButton("Сбросить");
        searchPanel.add(clearButton);
        toolbar.add(searchPanel, BorderLayout.WEST);
        JButton createButton = new JButton("＋ Новый пациент");
        createButton.setFont(createButton.getFont().deriveFont(Font.BOLD));
        toolbar.add(createButton, BorderLayout.EAST);
        add(toolbar, BorderLayout.NORTH);

        JPanel tablePanel = new JPanel(new BorderLayout(6, 6));
        JLabel tableTitle = new JLabel("Картотека пациентов");
        tableTitle.setFont(tableTitle.getFont().deriveFont(Font.BOLD, 16f));
        tablePanel.add(tableTitle, BorderLayout.NORTH);
        patientTable.setRowHeight(30);
        patientTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        patientTable.setAutoCreateRowSorter(true);
        patientTable.getTableHeader().setReorderingAllowed(false);
        patientTable.getColumnModel().getColumn(0).setPreferredWidth(90);
        patientTable.getColumnModel().getColumn(1).setPreferredWidth(220);
        patientTable.getColumnModel().getColumn(2).setPreferredWidth(105);
        patientTable.getColumnModel().getColumn(3).setPreferredWidth(135);
        tablePanel.add(new JScrollPane(patientTable), BorderLayout.CENTER);
        JPanel tableFooter = new JPanel(new BorderLayout());
        countLabel.setBorder(new EmptyBorder(3, 2, 0, 0));
        tableFooter.add(countLabel, BorderLayout.WEST);
        tableFooter.add(new JLabel("Двойной щелчок — перейти к планам лечения"), BorderLayout.EAST);
        tablePanel.add(tableFooter, BorderLayout.SOUTH);

        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));
        detailTabs.addTab("Карточка пациента", buildPatientCard());
        detailTabs.addTab("Планы лечения", planManagementPanel);
        rightPanel.add(detailTabs, BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tablePanel, rightPanel);
        splitPane.setResizeWeight(0.43);
        splitPane.setDividerLocation(450);
        splitPane.setContinuousLayout(true);
        add(splitPane, BorderLayout.CENTER);

        createButton.addActionListener(event -> createPatient());
        clearButton.addActionListener(event -> searchField.setText(""));
    }

    private JPanel buildPatientCard() {
        JPanel card = new JPanel(new BorderLayout(8, 8));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Карточка выбранного пациента"),
                new EmptyBorder(8, 8, 8, 8)));

        JPanel fields = new JPanel(new GridLayout(0, 2, 10, 7));
        fields.add(new JLabel("ФИО:"));
        fields.add(fullNameValue);
        fields.add(new JLabel("№ медицинской карты:"));
        fields.add(cardNumberValue);
        fields.add(new JLabel("Дата рождения:"));
        fields.add(birthDateValue);
        fields.add(new JLabel("Контактный телефон:"));
        fields.add(phoneValue);
        fields.add(new JLabel("Планы лечения:"));
        fields.add(plansCountValue);
        JPanel cardContent = new JPanel(new BorderLayout(8, 8));
        cardContent.add(fields, BorderLayout.NORTH);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        actions.add(editPhoneButton);
        cardContent.add(actions, BorderLayout.SOUTH);
        card.add(cardContent, BorderLayout.NORTH);
        editPhoneButton.setEnabled(false);
        editPhoneButton.addActionListener(event -> editPhone());
        return card;
    }

    private void wireEvents() {
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                refreshPatients(selectedPatient == null ? null : selectedPatient.getId());
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                refreshPatients(selectedPatient == null ? null : selectedPatient.getId());
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                refreshPatients(selectedPatient == null ? null : selectedPatient.getId());
            }
        });

        patientTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                int viewRow = patientTable.getSelectedRow();
                if (viewRow >= 0) {
                    int modelRow = patientTable.convertRowIndexToModel(viewRow);
                    selectPatient(patientModel.getPatientAt(modelRow));
                }
            }
        });
        patientTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent event) {
                if (event.getClickCount() == 2 && patientTable.getSelectedRow() >= 0) {
                    detailTabs.setSelectedIndex(1);
                }
            }
        });
    }

    private void createPatient() {
        PatientDialog.PatientData data = PatientDialog.showCreateDialog(this);
        if (data == null) {
            return;
        }
        try {
            Patient patient = facade.registerPatient(data.lastName(), data.firstName(),
                    data.middleName(), data.birthDate(), data.phone());
            searchField.setText("");
            refreshPatients(patient.getId());
            JOptionPane.showMessageDialog(this,
                    "Карточка пациента создана. Номер: " + patient.getMedicalCardNumber(),
                    "Пациент зарегистрирован", JOptionPane.INFORMATION_MESSAGE);
        } catch (RuntimeException exception) {
            showError("Не удалось зарегистрировать пациента", exception);
        }
    }

    private void editPhone() {
        if (selectedPatient == null) {
            return;
        }
        String phone = JOptionPane.showInputDialog(this, "Контактный телефон:",
                selectedPatient.getPhone() == null ? "" : selectedPatient.getPhone());
        if (phone == null) {
            return;
        }
        try {
            Patient updated = facade.updatePatientPhone(selectedPatient.getId(), phone);
            selectPatient(updated);
            refreshPatients(updated.getId());
        } catch (RuntimeException exception) {
            showError("Не удалось изменить телефон", exception);
        }
    }

    private void refreshPatients(UUID preferredPatientId) {
        List<Patient> patients = facade.searchPatients(searchField.getText());
        patientModel.setPatients(patients);
        countLabel.setText("Найдено: " + patients.size());

        if (preferredPatientId != null) {
            for (int modelRow = 0; modelRow < patientModel.getRowCount(); modelRow++) {
                if (patientModel.getPatientAt(modelRow).getId().equals(preferredPatientId)) {
                    int viewRow = patientTable.convertRowIndexToView(modelRow);
                    if (viewRow >= 0) {
                        patientTable.getSelectionModel().setSelectionInterval(viewRow, viewRow);
                        return;
                    }
                }
            }
        }
        if (patientModel.getRowCount() > 0) {
            patientTable.getSelectionModel().setSelectionInterval(0, 0);
        } else {
            selectPatient(null);
        }
    }

    private void selectPatient(Patient patient) {
        this.selectedPatient = patient;
        boolean selected = patient != null;
        fullNameValue.setText(selected ? patient.getFullName() : "—");
        cardNumberValue.setText(selected ? patient.getMedicalCardNumber() : "—");
        birthDateValue.setText(selected ? patient.getBirthDate().format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy")) : "—");
        phoneValue.setText(selected && patient.getPhone() != null ? patient.getPhone() : "—");
        plansCountValue.setText(selected
                ? String.valueOf(facade.getPlansForPatient(patient.getId()).size())
                : "—");
        editPhoneButton.setEnabled(selected);
        planManagementPanel.setPatient(patient);
    }

    public void openPatientPlan(Patient patient, TreatmentPlan plan) {
        if (patient == null) {
            return;
        }
        searchField.setText("");
        refreshPatients(patient.getId());
        selectPatient(patient);
        if (plan != null) {
            planManagementPanel.selectPlan(plan.getId());
        }
    }

    private void showError(String title, RuntimeException exception) {
        JOptionPane.showMessageDialog(this, exception.getMessage(), title,
                JOptionPane.WARNING_MESSAGE);
    }

    private static JLabel valueLabel() {
        JLabel label = new JLabel("—");
        label.setFont(label.getFont().deriveFont(Font.BOLD));
        return label;
    }
}
