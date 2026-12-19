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
import javax.swing.Box;
import javax.swing.BoxLayout;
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
import javax.swing.border.Border;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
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
    private final JTextArea activityLogArea = new JTextArea(4, 40);

    public ClinicalFlowFrame(QueueService queueService, ConsultationService consultationService) {
        super("CareFlow — Clinical Flow");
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
        AppTheme.styleTable(this.queueTable);

        this.strategyCombo = new JComboBox<>(new StrategyOption[]{
                new StrategyOption(new PriorityFirstStrategy()),
                new StrategyOption(new FifoStrategy()),
                new StrategyOption(new AgeBasedStrategy())
        });
        styleCombo(this.strategyCombo);
        styleCombo(this.priorityCombo);

        // This frame is opened from MainShell; closing it must not exit the whole application.
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(1140, 760));
        setSize(1240, 800);
        setLocationRelativeTo(null);
        getContentPane().setBackground(AppTheme.BG_MAIN);

        buildLayout();
        wireObservers();
        onQueueUpdated(queueService.getWaitingQueue());
    }

    private void buildLayout() {
        setLayout(new BorderLayout(0, 10));
        add(buildHeaderBanner(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(10, 10));
        body.setBackground(AppTheme.BG_MAIN);
        body.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));

        JPanel topPanel = new JPanel(new BorderLayout(10, 0));
        topPanel.setOpaque(false);
        topPanel.add(buildCheckInPanel(), BorderLayout.CENTER);
        topPanel.add(buildStrategyBar(), BorderLayout.EAST);
        body.add(topPanel, BorderLayout.NORTH);

        JSplitPane centerSplit = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                buildQueueBoardAndDoctorPanel(),
                buildConsultationAndPrescriptionPanel()
        );
        centerSplit.setResizeWeight(0.46);
        centerSplit.setBorder(null);
        centerSplit.setBackground(AppTheme.BG_MAIN);
        body.add(centerSplit, BorderLayout.CENTER);

        body.add(buildActivityLogPanel(), BorderLayout.SOUTH);
        add(body, BorderLayout.CENTER);
    }

    private JPanel buildHeaderBanner() {
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(AppTheme.SIDEBAR_BG);
        banner.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JLabel title = new JLabel("CareFlow — Clinical Flow");
        title.setFont(AppTheme.FONT_HEADING);
        title.setForeground(AppTheme.SIDEBAR_TEXT_ACTIVE);

        JLabel subtitle = new JLabel("Check-In Desk, Live Queue & Consultation Workspace");
        subtitle.setFont(AppTheme.FONT_SMALL);
        subtitle.setForeground(AppTheme.SIDEBAR_TEXT);

        JPanel textStack = new JPanel();
        textStack.setOpaque(false);
        textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));
        textStack.add(title);
        textStack.add(Box.createVerticalStrut(2));
        textStack.add(subtitle);

        banner.add(textStack, BorderLayout.WEST);
        return banner;
    }

    private JPanel buildStrategyBar() {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        AppTheme.styleCard(panel);
        panel.setPreferredSize(new Dimension(220, 0));

        JLabel heading = new JLabel("Ordering Strategy");
        AppTheme.styleHeadingLabel(heading);
        panel.add(heading, BorderLayout.NORTH);
        panel.add(strategyCombo, BorderLayout.CENTER);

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
        JPanel panel = new JPanel(new GridBagLayout());
        AppTheme.styleCard(panel);

        styleField(patientIdField, 110);
        styleField(patientNameField, 140);
        styleField(appointmentIdField, 110);
        styleField(doctorIdField, 110);
        styleField(ageField, 70);

        JButton checkInBtn = new JButton("Check In");
        AppTheme.stylePrimaryButton(checkInBtn);
        checkInBtn.addActionListener(e -> handleCheckIn());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel heading = new JLabel("1. Check-In Desk");
        AppTheme.styleHeadingLabel(heading);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 8;
        panel.add(heading, gbc);
        gbc.gridwidth = 1;

        addLabeledField(panel, gbc, 0, 1, "Patient ID:", patientIdField);
        addLabeledField(panel, gbc, 2, 1, "Name:", patientNameField);
        addLabeledField(panel, gbc, 4, 1, "Appt ID:", appointmentIdField);
        addLabeledField(panel, gbc, 6, 1, "Doctor ID:", doctorIdField);

        addLabeledField(panel, gbc, 0, 2, "Age:", ageField);
        addLabeledField(panel, gbc, 2, 2, "Priority:", priorityCombo);

        gbc.gridx = 4;
        gbc.gridy = 2;
        gbc.gridwidth = 4;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(checkInBtn, gbc);

        return panel;
    }

    private JPanel buildQueueBoardAndDoctorPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        AppTheme.styleCard(panel);

        JLabel heading = new JLabel("2 & 3. Live Queue Board & Doctor's Queue");
        AppTheme.styleHeadingLabel(heading);
        panel.add(heading, BorderLayout.NORTH);

        JScrollPane tableScroll = new JScrollPane(queueTable);
        styleScrollPane(tableScroll);
        panel.add(tableScroll, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        actions.setOpaque(false);

        JButton callNextBtn = new JButton("Call Next");
        JButton startVisitBtn = new JButton("Start Consultation");
        JButton noShowBtn = new JButton("Mark No-Show");
        JButton historyBtn = new JButton("Load History");

        AppTheme.stylePrimaryButton(callNextBtn);
        AppTheme.styleSuccessButton(startVisitBtn);
        AppTheme.styleDangerButton(noShowBtn);
        AppTheme.styleSecondaryButton(historyBtn);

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
        JPanel container = new JPanel(new BorderLayout(0, 10));
        container.setOpaque(false);

        JPanel header = new JPanel(new BorderLayout(0, 8));
        AppTheme.styleCard(header);

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        JLabel heading = new JLabel("4. Consultation Workspace");
        AppTheme.styleHeadingLabel(heading);
        AppTheme.styleMutedLabel(activePatientLabel);
        titleRow.add(heading, BorderLayout.WEST);
        titleRow.add(activePatientLabel, BorderLayout.EAST);
        header.add(titleRow, BorderLayout.NORTH);

        styleArea(historyArea);
        historyArea.setEditable(false);
        JScrollPane historyScroll = new JScrollPane(historyArea);
        styleScrollPane(historyScroll);
        historyScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER_LIGHT, 1),
                "Patient Medical History"
        ));
        header.add(historyScroll, BorderLayout.CENTER);
        container.add(header, BorderLayout.NORTH);

        JPanel formCard = new JPanel(new BorderLayout(0, 10));
        AppTheme.styleCard(formCard);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        styleField(symptomsField, 180);
        styleField(bpField, 120);
        styleField(hrField, 120);
        styleField(tempField, 120);
        styleField(spo2Field, 120);
        styleField(diagnosisField, 180);
        styleField(testsField, 180);
        styleArea(notesArea);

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
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        form.add(createLabel("Notes:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        JScrollPane notesScroll = new JScrollPane(notesArea);
        styleScrollPane(notesScroll);
        form.add(notesScroll, gbc);
        row++;

        JPanel rxPanel = new JPanel(new GridBagLayout());
        rxPanel.setBackground(AppTheme.BG_MAIN);
        rxPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        GridBagConstraints rxg = new GridBagConstraints();
        rxg.insets = new Insets(3, 4, 3, 4);
        rxg.anchor = GridBagConstraints.WEST;
        rxg.fill = GridBagConstraints.HORIZONTAL;

        JLabel rxHeading = new JLabel("5. Prescription Form (Optional)");
        AppTheme.styleHeadingLabel(rxHeading);
        rxg.gridx = 0;
        rxg.gridy = 0;
        rxg.gridwidth = 2;
        rxPanel.add(rxHeading, rxg);
        rxg.gridwidth = 1;

        styleField(medNameField, 160);
        styleField(dosageField, 120);
        styleField(frequencyField, 120);
        styleField(durationField, 120);
        styleField(instructionsField, 180);

        int rxRow = 1;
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
        AppTheme.styleSuccessButton(completeBtn);
        completeBtn.addActionListener(e -> handleCompleteConsultation());
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        form.add(completeBtn, gbc);

        JScrollPane formScroll = new JScrollPane(form);
        styleScrollPane(formScroll);
        formCard.add(formScroll, BorderLayout.CENTER);
        container.add(formCard, BorderLayout.CENTER);
        return container;
    }

    private JPanel buildActivityLogPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        AppTheme.styleCard(panel);

        JLabel heading = new JLabel("Observer Event Log");
        AppTheme.styleHeadingLabel(heading);
        panel.add(heading, BorderLayout.NORTH);

        styleArea(activityLogArea);
        activityLogArea.setEditable(false);
        JScrollPane logScroll = new JScrollPane(activityLogArea);
        styleScrollPane(logScroll);
        panel.add(logScroll, BorderLayout.CENTER);
        return panel;
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(AppTheme.FONT_BODY);
        label.setForeground(AppTheme.TEXT_PRIMARY);
        return label;
    }

    private void addLabeledField(JPanel panel, GridBagConstraints gbc, int x, int y, String text, Component field) {
        gbc.gridx = x;
        gbc.gridy = y;
        gbc.weightx = 0;
        panel.add(createLabel(text), gbc);

        gbc.gridx = x + 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private int addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JTextField field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        panel.add(createLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
        return row + 1;
    }

    private void styleField(JTextField field, int width) {
        AppTheme.styleTextField(field);
        field.setPreferredSize(new Dimension(width, 32));
    }

    private void styleCombo(JComboBox<?> combo) {
        combo.setFont(AppTheme.FONT_BODY);
        combo.setForeground(AppTheme.TEXT_PRIMARY);
        combo.setBackground(Color.WHITE);
        combo.setPreferredSize(new Dimension(150, 32));
    }

    private void styleArea(JTextArea area) {
        area.setFont(AppTheme.FONT_BODY);
        area.setForeground(AppTheme.TEXT_PRIMARY);
        area.setBackground(Color.WHITE);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        Border line = BorderFactory.createLineBorder(AppTheme.BORDER_LIGHT, 1);
        Border pad = BorderFactory.createEmptyBorder(6, 8, 6, 8);
        area.setBorder(BorderFactory.createCompoundBorder(line, pad));
    }

    private void styleScrollPane(JScrollPane pane) {
        pane.getViewport().setBackground(Color.WHITE);
        pane.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER_LIGHT, 1));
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