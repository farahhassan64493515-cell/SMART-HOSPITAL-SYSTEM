package gui;

import exception.HospitalException;
import model.MedicalRecord;
import model.Prescription;
import model.PriorityLevel;
import model.QueueEntry;
import observer.ConsultationListener;
import observer.QueueListener;
import service.ConsultationService;
import service.QueueService;
import strategy.AgeBasedStrategy;
import strategy.FifoStrategy;
import strategy.PriorityFirstStrategy;
import strategy.QueueOrderingStrategy;
import utility.Validator;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ClinicalFlowFrame extends JFrame implements QueueListener, ConsultationListener {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final QueueService queueService;
    private final ConsultationService consultationService;

    private final DefaultTableModel queueTableModel;
    private final JTable queueTable;
    private final JComboBox<StrategyOption> strategyCombo;

    // Check-in form fields
    private final JTextField patientIdField = new JTextField(10);
    private final JTextField patientNameField = new JTextField(14);
    private final JTextField appointmentIdField = new JTextField(10);
    private final JTextField doctorIdField = new JTextField("DOC-101", 10);
    private final JTextField ageField = new JTextField("30", 5);
    private final JComboBox<PriorityLevel> priorityCombo = new JComboBox<>(PriorityLevel.values());

    // Active consultation state
    private QueueEntry activeEntry;
    private final JLabel activePatientLabel = new JLabel("Active Visit: None");

    // Consultation workspace fields
    private final JTextField symptomsField = new JTextField(18);
    private final JTextField bpField = new JTextField(8);
    private final JTextField hrField = new JTextField(8);
    private final JTextField tempField = new JTextField(8);
    private final JTextField spo2Field = new JTextField(8);
    private final JTextField diagnosisField = new JTextField(18);
    private final JTextField testsField = new JTextField(18);
    private final JTextArea notesArea = new JTextArea(3, 24);
    private final JTextArea historyArea = new JTextArea(6, 28);

    // Prescription form fields
    private final JTextField medNameField = new JTextField(14);
    private final JTextField dosageField = new JTextField(10);
    private final JTextField frequencyField = new JTextField(12);
    private final JTextField durationField = new JTextField(10);
    private final JTextField instructionsField = new JTextField(18);

    // Event log
    private final JTextArea activityLogArea = new JTextArea(5, 40);

    public ClinicalFlowFrame(QueueService queueService, ConsultationService consultationService) {
        super("CareFlow — Clinical Flow (Member 3)");
        if (queueService == null || consultationService == null) {
            throw new IllegalArgumentException("QueueService and ConsultationService are required.");
        }
        this.queueService = queueService;
        this.consultationService = consultationService;

        this.queueTableModel = new DefaultTableModel(
                new Object[]{"Token", "Patient ID", "Name", "Age", "Priority", "Arrived", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        this.queueTable = new JTable(queueTableModel);
        this.queueTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        this.strategyCombo = new JComboBox<>(new StrategyOption[]{
                new StrategyOption(new PriorityFirstStrategy()),
                new StrategyOption(new FifoStrategy()),
                new StrategyOption(new AgeBasedStrategy())
        });

        // This frame is opened from MainShell; closing it must not exit the whole application.
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1180, 760);
        setLocationRelativeTo(null);

        buildLayout();
        wireObservers();
        onQueueUpdated(queueService.getWaitingQueue());
    }

    private void buildLayout() {
        setLayout(new BorderLayout(8, 8));

        JPanel topPanel = new JPanel(new BorderLayout(6, 6));
        topPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        topPanel.add(buildCheckInPanel(), BorderLayout.CENTER);
        topPanel.add(buildStrategyBar(), BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        JSplitPane centerSplit = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                buildQueueBoardAndDoctorPanel(),
                buildConsultationAndPrescriptionPanel()
        );
        centerSplit.setResizeWeight(0.45);
        add(centerSplit, BorderLayout.CENTER);

        add(buildActivityLogPanel(), BorderLayout.SOUTH);
    }

    private JPanel buildStrategyBar() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panel.setBorder(BorderFactory.createTitledBorder("Ordering Strategy"));
        panel.add(strategyCombo);

        strategyCombo.addActionListener(e -> {
            StrategyOption selected = (StrategyOption) strategyCombo.getSelectedItem();
            if (selected != null) {
                try {
                    queueService.setStrategy(selected.strategy());
                    appendLog("Strategy switched to: " + selected.strategy().getName());
                } catch (HospitalException ex) {
                    showError(ex.getMessage());
                }
            }
        });
        return panel;
    }

    private JPanel buildCheckInPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        panel.setBorder(BorderFactory.createTitledBorder("1. Check-In Desk"));

        panel.add(new JLabel("Patient ID:"));
        panel.add(patientIdField);
        panel.add(new JLabel("Name:"));
        panel.add(patientNameField);
        panel.add(new JLabel("Appt ID:"));
        panel.add(appointmentIdField);
        panel.add(new JLabel("Doctor ID:"));
        panel.add(doctorIdField);
        panel.add(new JLabel("Age:"));
        panel.add(ageField);
        panel.add(new JLabel("Priority:"));
        panel.add(priorityCombo);

        JButton checkInBtn = new JButton("Check In");
        checkInBtn.addActionListener(e -> handleCheckIn());
        panel.add(checkInBtn);
        return panel;
    }

    private JPanel buildQueueBoardAndDoctorPanel() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("2 & 3. Live Queue Board & Doctor's Queue"));

        panel.add(new JScrollPane(queueTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        JButton callNextBtn = new JButton("Call Next");
        JButton startVisitBtn = new JButton("Start Consultation");
        JButton noShowBtn = new JButton("Mark No-Show");
        JButton historyBtn = new JButton("Load History");

        callNextBtn.addActionListener(e -> handleCallNext());
        startVisitBtn.addActionListener(e -> handleStartConsultation());
        noShowBtn.addActionListener(e -> handleMarkNoShow());
        historyBtn.addActionListener(e -> handleLoadSelectedHistory());

        actions.add(callNextBtn);
        actions.add(startVisitBtn);
        actions.add(noShowBtn);
        actions.add(historyBtn);

        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildConsultationAndPrescriptionPanel() {
        JPanel container = new JPanel(new BorderLayout(6, 6));
        container.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));

        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createTitledBorder("4. Consultation Workspace"));
        activePatientLabel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        header.add(activePatientLabel, BorderLayout.WEST);

        historyArea.setEditable(false);
        historyArea.setBorder(BorderFactory.createTitledBorder("Patient Medical History"));
        header.add(new JScrollPane(historyArea), BorderLayout.SOUTH);
        container.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 4, 3, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        row = addRow(form, gbc, row, "Symptoms:", symptomsField);
        row = addRow(form, gbc, row, "BP:", bpField);
        row = addRow(form, gbc, row, "Heart Rate:", hrField);
        row = addRow(form, gbc, row, "Temp:", tempField);
        row = addRow(form, gbc, row, "SpO2:", spo2Field);
        row = addRow(form, gbc, row, "Diagnosis*:", diagnosisField);
        row = addRow(form, gbc, row, "Tests (comma-sep):", testsField);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        form.add(new JLabel("Notes:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        form.add(new JScrollPane(notesArea), gbc);
        row++;

        JPanel rxPanel = new JPanel(new GridBagLayout());
        rxPanel.setBorder(BorderFactory.createTitledBorder("5. Prescription Form (Optional)"));
        GridBagConstraints rxg = new GridBagConstraints();
        rxg.insets = new Insets(2, 4, 2, 4);
        rxg.anchor = GridBagConstraints.WEST;
        rxg.fill = GridBagConstraints.HORIZONTAL;

        int rxRow = 0;
        rxRow = addRow(rxPanel, rxg, rxRow, "Medication:", medNameField);
        rxRow = addRow(rxPanel, rxg, rxRow, "Dosage:", dosageField);
        rxRow = addRow(rxPanel, rxg, rxRow, "Frequency:", frequencyField);
        rxRow = addRow(rxPanel, rxg, rxRow, "Duration:", durationField);
        addRow(rxPanel, rxg, rxRow, "Instructions:", instructionsField);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        form.add(rxPanel, gbc);
        row++;

        JButton completeBtn = new JButton("Complete Consultation & Issue Rx");
        completeBtn.addActionListener(e -> handleCompleteConsultation());
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        form.add(completeBtn, gbc);

        container.add(new JScrollPane(form), BorderLayout.CENTER);
        return container;
    }

    private int addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JTextField field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
        return row + 1;
    }

    private JPanel buildActivityLogPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Observer Event Log"));
        activityLogArea.setEditable(false);
        panel.add(new JScrollPane(activityLogArea), BorderLayout.CENTER);
        return panel;
    }

    private void wireObservers() {
        queueService.addListener(this);
        consultationService.addListener(this);
    }

    private void handleCheckIn() {
        try {
            if (!Validator.isValidAge(ageField.getText().trim())) {
                throw new exception.ValidationException("Age must be a valid integer between 0 and 135.");
            }
            int age = Integer.parseInt(ageField.getText().trim());
            QueueEntry entry = queueService.checkIn(
                    patientIdField.getText(),
                    patientNameField.getText(),
                    appointmentIdField.getText(),
                    doctorIdField.getText(),
                    (PriorityLevel) priorityCombo.getSelectedItem(),
                    age
            );
            clearCheckInForm();
            appendLog("Checked in " + entry.getTokenNumber() + " (" + entry.getPatientName() + ")");
        } catch (HospitalException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleCallNext() {
        try {
            QueueEntry next = queueService.callNext();
            activeEntry = next;
            refreshActivePatientHeader();
            loadHistoryForPatient(next.getPatientId());
            appendLog("Called next token: " + next.getTokenNumber() + " (" + next.getPatientName() + ")");
        } catch (HospitalException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleStartConsultation() {
        try {
            QueueEntry target = (activeEntry != null) ? activeEntry : getSelectedQueueEntry();
            if (target == null) {
                throw new exception.ValidationException("Call a patient or select a queue row first.");
            }
            consultationService.startConsultation(target);
            activeEntry = target;
            refreshActivePatientHeader();
            loadHistoryForPatient(target.getPatientId());
            queueTable.repaint();
            appendLog("Started consultation for " + target.getTokenNumber());
        } catch (HospitalException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleMarkNoShow() {
        try {
            QueueEntry target = getSelectedQueueEntry();
            if (target == null) {
                throw new exception.ValidationException("Select a patient row in the queue to mark no-show.");
            }
            queueService.markNoShow(target);
            if (target.equals(activeEntry)) {
                activeEntry = null;
                refreshActivePatientHeader();
            }
            appendLog("Marked no-show: " + target.getTokenNumber());
        } catch (HospitalException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleLoadSelectedHistory() {
        QueueEntry selected = getSelectedQueueEntry();
        if (selected == null) {
            showError("Select a patient row to view medical history.");
            return;
        }
        try {
            loadHistoryForPatient(selected.getPatientId());
        } catch (HospitalException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleCompleteConsultation() {
        try {
            if (activeEntry == null) {
                throw new exception.ValidationException("No active consultation. Call or start a visit first.");
            }

            List<String> tests = new ArrayList<>();
            if (!Validator.isEmpty(testsField.getText())) {
                Arrays.stream(testsField.getText().split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .forEach(tests::add);
            }

            ConsultationService.ConsultationResult result = consultationService.completeConsultation(
                    activeEntry,
                    symptomsField.getText(),
                    bpField.getText(),
                    hrField.getText(),
                    tempField.getText(),
                    spo2Field.getText(),
                    diagnosisField.getText(),
                    notesArea.getText(),
                    tests,
                    medNameField.getText(),
                    dosageField.getText(),
                    frequencyField.getText(),
                    durationField.getText(),
                    instructionsField.getText()
            );

            clearConsultationForms();
            activeEntry = null;
            refreshActivePatientHeader();
            queueTable.repaint();
            appendLog("Completed visit -> Record " + result.getRecord().getId()
                    + (result.getPrescription() != null ? ", Rx " + result.getPrescription().getId() : ""));
        } catch (HospitalException ex) {
            showError(ex.getMessage());
        }
    }

    private void loadHistoryForPatient(String patientId) {
        List<MedicalRecord> records = consultationService.getPatientHistory(patientId);
        if (records.isEmpty()) {
            historyArea.setText("No previous medical records found for " + patientId + ".");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (MedicalRecord rec : records) {
            sb.append(rec.getVisitDate().toLocalDate())
                    .append(" | ").append(rec.getId())
                    .append(" | ").append(rec.getDiagnosis())
                    .append("\n");
        }
        historyArea.setText(sb.toString());
    }

    private QueueEntry getSelectedQueueEntry() {
        int row = queueTable.getSelectedRow();
        if (row < 0) {
            return null;
        }
        String token = (String) queueTableModel.getValueAt(row, 0);
        for (QueueEntry entry : queueService.getWaitingQueue()) {
            if (entry.getTokenNumber().equals(token)) {
                return entry;
            }
        }
        return null;
    }

    private void refreshActivePatientHeader() {
        if (activeEntry == null) {
            activePatientLabel.setText("Active Visit: None");
        } else {
            activePatientLabel.setText("Active Visit: " + activeEntry.getTokenNumber()
                    + " — " + activeEntry.getPatientName()
                    + " (" + activeEntry.getStatus() + ")");
        }
    }

    private void clearCheckInForm() {
        patientIdField.setText("");
        patientNameField.setText("");
        appointmentIdField.setText("");
        ageField.setText("30");
        priorityCombo.setSelectedIndex(0);
    }

    private void clearConsultationForms() {
        symptomsField.setText("");
        bpField.setText("");
        hrField.setText("");
        tempField.setText("");
        spo2Field.setText("");
        diagnosisField.setText("");
        testsField.setText("");
        notesArea.setText("");
        medNameField.setText("");
        dosageField.setText("");
        frequencyField.setText("");
        durationField.setText("");
        instructionsField.setText("");
    }

    private void appendLog(String message) {
        activityLogArea.append("[" + java.time.LocalTime.now().format(TIME_FMT) + "] " + message + "\n");
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Clinical Flow Error", JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public void onQueueUpdated(List<QueueEntry> currentQueue) {
        Runnable update = () -> {
            queueTableModel.setRowCount(0);
            for (QueueEntry entry : currentQueue) {
                queueTableModel.addRow(new Object[]{
                        entry.getTokenNumber(),
                        entry.getPatientId(),
                        entry.getPatientName(),
                        entry.getPatientAge(),
                        entry.getPriority(),
                        entry.getArrivalTime().format(TIME_FMT),
                        entry.getStatus()
                });
            }
        };
        if (SwingUtilities.isEventDispatchThread()) {
            update.run();
        } else {
            SwingUtilities.invokeLater(update);
        }
    }

    @Override
    public void onConsultationCompleted(MedicalRecord record, Prescription prescription) {
        Runnable update = () -> {
            appendLog("Observer notified: Consultation completed for patient " + record.getPatientId()
                    + " (Record " + record.getId() + ")");
            loadHistoryForPatient(record.getPatientId());
        };
        if (SwingUtilities.isEventDispatchThread()) {
            update.run();
        } else {
            SwingUtilities.invokeLater(update);
        }
    }

    private record StrategyOption(QueueOrderingStrategy strategy) {
        @Override
        public String toString() {
            return strategy.getName();
        }
    }
}
