package gui;

import app.AppContext;
import exception.UnauthorizedAccessException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import model.Department;
import model.Doctor;
import model.Invoice;
import model.MedicalRecord;
import model.Medication;
import model.PaymentStatus;
import model.User;

public class ReportsScreen extends JPanel {
    private final AppContext context;
    private final User loggedInUser;

    private JLabel titleLbl;
    private JComboBox<String> reportTypeCmb;
    private JTextField searchTxt;
    private JButton generateBtn;
    private JButton clearBtn;

    private JLabel totalLbl;
    private JLabel activeLbl;
    private JLabel inactiveLbl;

    private JTable reportTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;

    public ReportsScreen(AppContext context, User loggedInUser) {
        this.context = context;
        this.loggedInUser = loggedInUser;

        buildUI();
        applyTheme();
        wireEvents();
        generateReport();
    }

    private void buildUI() {
        setLayout(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // --- North: Title + Filter Bar + Summary Row ---
        JPanel northPanel = new JPanel(new BorderLayout(0, 10));
        northPanel.setOpaque(false);

        titleLbl = new JLabel("System Reports");
        northPanel.add(titleLbl, BorderLayout.NORTH);

        JPanel controlsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        controlsRow.setOpaque(false);

        JLabel typeLbl = new JLabel("Report:");
        typeLbl.setFont(AppTheme.FONT_BODY);
        typeLbl.setForeground(AppTheme.TEXT_PRIMARY);

        reportTypeCmb = new JComboBox<>(new String[]{
                    "Doctors by Department",
                    "Users Summary",
                    "Departments Overview",
                    "Consultations Summary",
                    "Appointments Summary",
                    "Low-Stock Medication",
                    "Revenue Report"
                });
        reportTypeCmb.setFont(AppTheme.FONT_BODY);
        reportTypeCmb.setForeground(AppTheme.TEXT_PRIMARY);
        reportTypeCmb.setBackground(Color.WHITE);

        JLabel searchLbl = new JLabel("Search:");
        searchLbl.setFont(AppTheme.FONT_BODY);
        searchLbl.setForeground(AppTheme.TEXT_PRIMARY);

        searchTxt = new JTextField(18);
        generateBtn = new JButton("Generate Report");
        clearBtn = new JButton("Clear Filter");

        controlsRow.add(typeLbl);
        controlsRow.add(reportTypeCmb);
        controlsRow.add(searchLbl);
        controlsRow.add(searchTxt);
        controlsRow.add(generateBtn);
        controlsRow.add(clearBtn);

        JPanel summaryRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 6));
        summaryRow.setOpaque(false);
        totalLbl = new JLabel("Total: 0");
        activeLbl = new JLabel("Active: 0");
        inactiveLbl = new JLabel("Inactive: 0");
        summaryRow.add(totalLbl);
        summaryRow.add(activeLbl);
        summaryRow.add(inactiveLbl);

        JPanel filterAndSummary = new JPanel(new BorderLayout(0, 8));
        filterAndSummary.setOpaque(false);
        filterAndSummary.add(controlsRow, BorderLayout.NORTH);
        filterAndSummary.add(summaryRow, BorderLayout.SOUTH);

        northPanel.add(filterAndSummary, BorderLayout.CENTER);
        add(northPanel, BorderLayout.NORTH);

        // --- Center: Sortable & Filterable Table ---
        tableModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        reportTable = new JTable(tableModel);
        sorter = new TableRowSorter<>(tableModel);
        reportTable.setRowSorter(sorter);

        JScrollPane scrollPane = new JScrollPane(reportTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);
    }

    private void applyTheme() {
        setBackground(AppTheme.BG_MAIN);
        AppTheme.styleTitleLabel(titleLbl);
        AppTheme.styleTextField(searchTxt);
        AppTheme.stylePrimaryButton(generateBtn);
        AppTheme.styleSecondaryButton(clearBtn);
        AppTheme.styleTable(reportTable);

        totalLbl.setFont(AppTheme.FONT_BODY);
        totalLbl.setForeground(AppTheme.TEXT_PRIMARY);
        activeLbl.setFont(AppTheme.FONT_BODY);
        activeLbl.setForeground(AppTheme.TEXT_PRIMARY);
        inactiveLbl.setFont(AppTheme.FONT_BODY);
        inactiveLbl.setForeground(AppTheme.TEXT_PRIMARY);
    }

    private void wireEvents() {
        generateBtn.addActionListener(e -> generateReport());
        reportTypeCmb.addActionListener(e -> generateReport());

        clearBtn.addActionListener(e -> {
            searchTxt.setText("");
            applyFilter();
        });

        searchTxt.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                applyFilter();
            }
        });
    }

    private void applyFilter() {
        String text = searchTxt.getText().trim();
        if (text.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(text)));
        }
    }

    private void generateReport() {
        String selected = (String) reportTypeCmb.getSelectedItem();
        if (selected == null) {
            return;
        }

        // Clear filter before rebuilding columns
        sorter.setRowFilter(null);
        tableModel.setRowCount(0);

        int total = 0;
        int active = 0;
        int inactive = 0;

        try {
            switch (selected) {
                case "Doctors by Department":
                    tableModel.setColumnIdentifiers(new String[]{
                        "ID", "Doctor Name", "Specialty", "Department ID", "Slot (min)", "Fee", "Status"
                    });
                    List<Doctor> doctors = context.getDoctorService().getAllDoctors();
                    for (Doctor d : doctors) {
                        boolean isActive = d.getActiveStatus();
                        total++;
                        if (isActive) active++; else inactive++;
                        tableModel.addRow(new Object[]{
                            d.getId(),
                            d.getName(),
                            d.getSpecialty(),
                            d.getDepartmentId(),
                            d.getSlotDurationMinutes(),
                            d.getConsultationFee(),
                            isActive ? "Active" : "Inactive"
                        });
                    }
                    break;

                case "Users Summary":
                    tableModel.setColumnIdentifiers(new String[]{
                        "ID", "Name", "Username", "Role", "Status"
                    });
                    List<User> users = context.getAuthService().getAllUsers();
                    for (User u : users) {
                        boolean isActive = u.getActiveStatus();
                        total++;
                        if (isActive) active++; else inactive++;
                        tableModel.addRow(new Object[]{
                            u.getId(),
                            u.getName(),
                            u.getUsername(),
                            u.getRoleStr(),
                            isActive ? "Active" : "Inactive"
                        });
                    }
                    break;

                case "Departments Overview":
                    tableModel.setColumnIdentifiers(new String[]{
                        "ID", "Name", "Description", "Status"
                    });
                    List<Department> depts = context.getDepartmentService().getAllDepartments();
                    for (Department d : depts) {
                        boolean isActive = d.getActiveStatus();
                        total++;
                        if (isActive) active++; else inactive++;
                        tableModel.addRow(new Object[]{
                            d.getId(),
                            d.getName(),
                            d.getDescription(),
                            isActive ? "Active" : "Inactive"
                        });
                    }
                    break;
                case "Consultations Summary":
                    tableModel.setColumnIdentifiers(new String[]{
                        "Record ID", "Patient ID", "Doctor ID", "Diagnosis", "Visit Date"
                    });
                    if (context != null && context.getConsultationService() != null) {
                        List<MedicalRecord> records = context.getConsultationService().getAllRecords();
                        for (MedicalRecord rec : records) {
                            total++;
                            tableModel.addRow(new Object[]{
                                rec.getId(),
                                rec.getPatientId(),
                                rec.getDoctorId(),
                                rec.getDiagnosis(),
                                rec.getVisitDate() != null ? rec.getVisitDate().toLocalDate() : "-"
                            });
                        }
                    }
                    activeLbl.setText("Active: -");
                    inactiveLbl.setText("Inactive: -");
                    break;
                case "Appointments Summary":
                    tableModel.setColumnIdentifiers(new String[]{
                        "ID", "Patient", "Doctor", "Date", "Time", "Status"
                    });
                    for (model.Appointment a : context.getAppointmentService().getAllAppointments()) {
                        total++;
                        if (a.occupiesSlot()) active++; else inactive++;   // cancelled / no-show = inactive
                        tableModel.addRow(new Object[]{
                            a.getAppointmentId(),
                            FrontDeskStats.patientName(context, a.getPatientId()),
                            "Dr. " + FrontDeskStats.doctorName(context, a.getDoctorId()),
                            a.getAppointmentDate(),
                            a.getStartTime() + " - " + a.getEndTime(),
                            a.getStatus()
                        });
                    }
                    
                    break;

                case "Low-Stock Medication":
                    tableModel.setColumnIdentifiers(new String[]{
                        "ID", "Medication", "Stock", "Reorder Level", "Unit Price", "Status"
                    });
                    List<Medication> lowStock = context.getPharmacyService().getLowStockMedication();
                    for (Medication medication : lowStock) {
                        total++;
                        if (medication.getStockQuantity() == 0) {
                            inactive++;
                        } else {
                            active++;
                        }
                        tableModel.addRow(new Object[]{
                            medication.getId(),
                            medication.getName(),
                            medication.getStockQuantity(),
                            medication.getReorderThreshold(),
                            medication.getUnitPrice(),
                            medication.getStockQuantity() == 0 ? "Out of Stock" : "Low Stock"
                        });
                    }
                    break;

                case "Revenue Report":
                    tableModel.setColumnIdentifiers(new String[]{
                        "Invoice ID", "Patient", "Date", "Total", "Paid", "Remaining", "Status"
                    });
                    List<Invoice> invoices = context.getBillingService().getAllInvoices();
                    for (Invoice invoice : invoices) {
                        total++;
                        PaymentStatus status = invoice.getPaymentStatus();
                        if (status == PaymentStatus.PAID) {
                            active++;
                        } else {
                            inactive++;
                        }
                        tableModel.addRow(new Object[]{
                            invoice.getId(),
                            FrontDeskStats.patientName(context, invoice.getPatientId()),
                            invoice.getCreatedAt() != null ? invoice.getCreatedAt().toLocalDate() : "-",
                            invoice.getTotal(),
                            invoice.getAmountPaid(),
                            invoice.getBalance(),
                            status
                        });
                    }
                    break;

            }
            // Re-attach sorter cleanly after column changes
            sorter = new TableRowSorter<>(tableModel);
            reportTable.setRowSorter(sorter);
            applyFilter();

            totalLbl.setText("Total: " + total);
            if (!"Consultations Summary".equals(selected)) {
                activeLbl.setText("Active: " + active);
                inactiveLbl.setText("Inactive: " + inactive);
            }

        } catch (UnauthorizedAccessException e) {
            JOptionPane.showMessageDialog(
                this,
                "You do not have permission to generate this report.",
                "Access Denied",
                JOptionPane.ERROR_MESSAGE
            );
            totalLbl.setText("Total: -");
            activeLbl.setText("Active: -");
            inactiveLbl.setText("Inactive: -");
        }
    }
}
