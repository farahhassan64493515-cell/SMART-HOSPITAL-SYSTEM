package gui;

import app.AppContext;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import model.Appointment;
import model.Doctor;
import model.Invoice;
import model.MedicalRecord;
import model.Patient;
import service.IAppointmentService;
import service.IPatientService;

// Member 2 - Patient Directory screen: list, search, add, edit and view profile.
public class PatientPanel extends JPanel {

    private final AppContext context;
    private final IPatientService patientService;
    private final IAppointmentService appointmentService;

    private final JTextField searchField = new JTextField();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Name", "Phone", "Date of Birth", "Age", "Address", "Emergency Contact"}, 0) {
        @Override
        public boolean isCellEditable(int row, int col) {
            return false; // table is read-only; editing happens in the form
        }
    };
    private final JTable table = new JTable(tableModel);

    public PatientPanel(AppContext context) {
        this.context = context;
        this.patientService = context.getPatientService();
        this.appointmentService = context.getAppointmentService();
        buildUi();
        loadPatients(patientService.getAllPatients());
    }

    // ------------------------------------------------------------------ UI

    private void buildUi() {
        setLayout(new BorderLayout(0, AppTheme.PADDING_SMALL));
        setBackground(AppTheme.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(AppTheme.PADDING_SMALL, AppTheme.PADDING_SMALL,
                AppTheme.PADDING_SMALL, AppTheme.PADDING_SMALL));

        // Top bar: search + action buttons
        JPanel top = new JPanel(new BorderLayout(AppTheme.PADDING_SMALL, 0));
        AppTheme.styleCard(top);

        JPanel searchBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        searchBox.setOpaque(false);
        JLabel searchLbl = new JLabel("Search (ID, name or phone):");
        AppTheme.styleMutedLabel(searchLbl);
        AppTheme.styleTextField(searchField);
        JButton searchBtn = new JButton("Search");
        JButton clearBtn = new JButton("Clear");
        AppTheme.stylePrimaryButton(searchBtn);
        AppTheme.styleSecondaryButton(clearBtn);
        searchBox.add(searchLbl);
        searchBox.add(searchField);
        searchBox.add(searchBtn);
        searchBox.add(clearBtn);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actions.setOpaque(false);
        JButton addBtn = new JButton("Add Patient");
        JButton editBtn = new JButton("Edit");
        JButton profileBtn = new JButton("View Profile");
        AppTheme.styleSuccessButton(addBtn);
        AppTheme.styleSecondaryButton(editBtn);
        AppTheme.styleSecondaryButton(profileBtn);
        actions.add(addBtn);
        actions.add(editBtn);
        actions.add(profileBtn);

        top.add(searchBox, BorderLayout.WEST);
        top.add(actions, BorderLayout.EAST);

        // Table
        AppTheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(AppTheme.BG_CARD);
        scroll.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER_LIGHT));

        add(top, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        // Actions
        searchBtn.addActionListener(e -> loadPatients(patientService.search(searchField.getText())));
        searchField.addActionListener(e -> searchBtn.doClick()); // Enter key searches
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            loadPatients(patientService.getAllPatients());
        });
        addBtn.addActionListener(e -> openForm(null));
        editBtn.addActionListener(e -> {
            Patient p = getSelectedPatient();
            if (p != null) {
                openForm(p);
            }
        });
        profileBtn.addActionListener(e -> {
            Patient p = getSelectedPatient();
            if (p != null) {
                openProfile(p);
            }
        });
    }

    private void loadPatients(List<Patient> patients) {
        tableModel.setRowCount(0);
        for (Patient p : patients) {
            tableModel.addRow(new Object[]{
                p.getPatientId(), p.getName(), p.getPhone(), p.getDateOfBirth(),
                p.getAge(), p.getAddress(), p.getEmergencyContact()
            });
        }
    }

    private Patient getSelectedPatient() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a patient first.",
                    "No selection", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        String id = (String) tableModel.getValueAt(row, 0);
        return patientService.getPatientById(id);
    }

    // ------------------------------------------------------------------ Add / Edit form

    // existing == null means "Add", otherwise "Edit"
    private void openForm(Patient existing) {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, existing == null ? "Add Patient" : "Edit Patient " + existing.getPatientId(),
                JDialog.ModalityType.APPLICATION_MODAL);

        JTextField nameField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField addressField = new JTextField();
        JTextField emergencyField = new JTextField();
        JSpinner dobSpinner = new JSpinner(new SpinnerDateModel());
        dobSpinner.setEditor(new JSpinner.DateEditor(dobSpinner, "yyyy-MM-dd"));
        for (JTextField f : new JTextField[]{nameField, phoneField, addressField, emergencyField}) {
            AppTheme.styleTextField(f);
        }

        if (existing != null) {
            nameField.setText(existing.getName());
            phoneField.setText(existing.getPhone());
            addressField.setText(existing.getAddress());
            emergencyField.setText(existing.getEmergencyContact());
            dobSpinner.setValue(toDate(existing.getDateOfBirth()));
        } else {
            dobSpinner.setValue(toDate(LocalDate.of(2000, 1, 1)));
        }

        JPanel form = new JPanel(new GridBagLayout());
        AppTheme.styleCard(form);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;
        String[] labels = {"Full name", "Phone", "Address", "Date of birth", "Emergency contact"};
        java.awt.Component[] fields = {nameField, phoneField, addressField, dobSpinner, emergencyField};
        for (int i = 0; i < labels.length; i++) {
            c.gridx = 0;
            c.gridy = i;
            c.weightx = 0;
            JLabel l = new JLabel(labels[i]);
            l.setFont(AppTheme.FONT_BODY);
            form.add(l, c);
            c.gridx = 1;
            c.weightx = 1;
            form.add(fields[i], c);
        }

        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");
        AppTheme.stylePrimaryButton(saveBtn);
        AppTheme.styleSecondaryButton(cancelBtn);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setBackground(AppTheme.BG_CARD);
        buttons.add(cancelBtn);
        buttons.add(saveBtn);
        c.gridx = 0;
        c.gridy = labels.length;
        c.gridwidth = 2;
        form.add(buttons, c);

        saveBtn.addActionListener(e -> {
            try {
                LocalDate dob = toLocalDate((Date) dobSpinner.getValue());
                Patient saved;
                if (existing == null) {
                    saved = patientService.registerPatient(nameField.getText(), phoneField.getText(),
                            addressField.getText(), dob, emergencyField.getText());
                } else {
                    saved = patientService.updatePatient(existing.getPatientId(), nameField.getText(),
                            phoneField.getText(), addressField.getText(), dob, emergencyField.getText());
                }
                JOptionPane.showMessageDialog(dialog, "Patient saved: " + saved.getPatientId(),
                        "Saved", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                loadPatients(patientService.getAllPatients());
            } catch (RuntimeException ex) {
                // ValidationException messages are written for the user
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Cannot save patient",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
        cancelBtn.addActionListener(e -> dialog.dispose());

        dialog.setContentPane(form);
        dialog.setSize(440, 360);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // ------------------------------------------------------------------ Profile

    private void openProfile(Patient p) {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, "Patient Profile - " + p.getName(),
                JDialog.ModalityType.APPLICATION_MODAL);

        // Info card
        JPanel info = new JPanel(new GridBagLayout());
        AppTheme.styleCard(info);
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(3, 6, 3, 16);
        String[][] rows = {
            {"ID", p.getPatientId()}, {"Name", p.getName()}, {"Phone", p.getPhone()},
            {"Date of birth", p.getDateOfBirth() + "  (age " + p.getAge() + ")"},
            {"Address", p.getAddress()}, {"Emergency contact", p.getEmergencyContact()}
        };
        for (int i = 0; i < rows.length; i++) {
            c.gridx = (i % 2) * 2;
            c.gridy = i / 2;
            JLabel k = new JLabel(rows[i][0] + ":");
            AppTheme.styleMutedLabel(k);
            info.add(k, c);
            c.gridx++;
            JLabel v = new JLabel(rows[i][1]);
            v.setFont(AppTheme.FONT_BODY);
            info.add(v, c);
        }

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(AppTheme.FONT_BUTTON);

        // Appointments tab (Member 2)
        DefaultTableModel apptModel = readOnlyModel("ID", "Date", "Time", "Doctor", "Status");
        for (Appointment a : appointmentService.getAppointmentsByPatient(p.getPatientId())) {
            apptModel.addRow(new Object[]{a.getAppointmentId(), a.getAppointmentDate(),
                a.getStartTime() + " - " + a.getEndTime(), doctorName(a.getDoctorId()), a.getStatus()});
        }
        tabs.addTab("Appointments", tableScroll(apptModel));

        // Medical history tab (from Member 3's ConsultationService)
        DefaultTableModel historyModel = readOnlyModel("Record", "Visit date", "Doctor", "Diagnosis");
        try {
            for (MedicalRecord r : context.getConsultationService().getPatientHistory(p.getPatientId())) {
                historyModel.addRow(new Object[]{r.getRecordId(), r.getVisitDate().toLocalDate(),
                    doctorName(r.getDoctorId()), r.getDiagnosis()});
            }
        } catch (RuntimeException ex) {
            historyModel.addRow(new Object[]{"-", "-", "-", "History not available: " + ex.getMessage()});
        }
        tabs.addTab("Medical History", tableScroll(historyModel));

        // Invoices tab: read-only view supplied by Member 4's BillingService.
        DefaultTableModel invoiceModel = readOnlyModel("Invoice", "Created", "Total", "Paid", "Balance", "Status");
        try {
            for (Invoice invoice : context.getBillingService().findByPatient(p.getPatientId())) {
                invoiceModel.addRow(new Object[]{invoice.getId(), invoice.getCreatedAt().toLocalDate(),
                    invoice.getTotal(), invoice.getAmountPaid(), invoice.getBalance(), invoice.getPaymentStatus()});
            }
        } catch (RuntimeException ex) {
            invoiceModel.addRow(new Object[]{"-", "-", "-", "-", "-", "Invoices unavailable: " + ex.getMessage()});
        }
        tabs.addTab("Invoices", tableScroll(invoiceModel));

        JPanel content = new JPanel(new BorderLayout(0, AppTheme.PADDING_SMALL));
        content.setBackground(AppTheme.BG_MAIN);
        content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        content.add(info, BorderLayout.NORTH);
        content.add(tabs, BorderLayout.CENTER);

        dialog.setContentPane(content);
        dialog.setSize(720, 480);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // ------------------------------------------------------------------ helpers

    private String doctorName(String doctorId) {
        try {
            Doctor d = context.getDoctorService().getDoctorById(doctorId);
            return "Dr. " + d.getName();
        } catch (RuntimeException ex) {
            return doctorId;
        }
    }

    private static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
    }

    private static JScrollPane tableScroll(DefaultTableModel model) {
        JTable t = new JTable(model);
        AppTheme.styleTable(t);
        JScrollPane s = new JScrollPane(t);
        s.getViewport().setBackground(AppTheme.BG_CARD);
        return s;
    }

    static Date toDate(LocalDate d) {
        return Date.from(d.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    static LocalDate toLocalDate(Date d) {
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
}
