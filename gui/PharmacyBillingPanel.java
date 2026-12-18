package gui;

import app.AppContext;
import model.Invoice;
import model.Medication;
import model.Payment;
import model.Prescription;
import model.Role;
import model.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

/** Swing screens for the pharmacy inventory, prescription fulfillment, and billing workflows. */
public class PharmacyBillingPanel extends JPanel {
    private final AppContext context;
    private final User user;
    private final boolean canUsePharmacy;
    private final boolean canUseBilling;
    private final DefaultTableModel inventoryModel = readOnlyModel("ID", "Medication", "Unit Price", "Stock", "Reorder At", "Status");
    private final DefaultTableModel prescriptionModel = readOnlyModel("Prescription", "Patient", "Medication", "Available", "Dosage", "Frequency", "Duration", "Instructions");
    private final DefaultTableModel invoiceModel = readOnlyModel("Invoice", "Patient", "Consultation", "Total", "Paid", "Balance", "Status");
    private final JTable inventoryTable = new JTable(inventoryModel);
    private final JTable prescriptionTable = new JTable(prescriptionModel);
    private final JTable invoiceTable = new JTable(invoiceModel);
    private final JLabel medicationCountLabel = metricValue("0");
    private final JLabel lowStockLabel = metricValue("0");
    private final JLabel outOfStockLabel = metricValue("0");

    public PharmacyBillingPanel(AppContext context, User user) {
        if (context == null || user == null) throw new IllegalArgumentException("Application context and user are required.");
        this.context = context;
        this.user = user;
        this.canUsePharmacy = user.getRole() == Role.ADMIN || user.getRole() == Role.PHARMACIST;
        this.canUseBilling = user.getRole() == Role.ADMIN || user.getRole() == Role.ACCOUNTANT;
        setLayout(new BorderLayout());
        setBackground(AppTheme.BG_MAIN);

        JTabbedPane tabs = new JTabbedPane();
        if (canUsePharmacy) {
            tabs.addTab("Pending Prescriptions", buildPrescriptionTab());
            tabs.addTab("Inventory", buildInventoryTab());
        }
        if (canUseBilling) {
            tabs.addTab("Invoices & Payments", buildBillingTab());
        }
        add(tabs, BorderLayout.CENTER);
        refreshAll();
    }

    private JPanel buildPrescriptionTab() {
        JPanel panel = new JPanel(new BorderLayout(16, 16));
        panel.setBackground(AppTheme.BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(22, 24, 24, 24));
        panel.add(sectionHeader("Pending Prescriptions", "Review medication availability before dispensing."), BorderLayout.NORTH);

        JPanel tableCard = new JPanel(new BorderLayout(12, 12));
        AppTheme.styleCard(tableCard);
        tableCard.add(tableToolbar("Prescription queue", "Select a prescription to dispense or reject.",
                prescriptionActions()), BorderLayout.NORTH);
        AppTheme.styleTable(prescriptionTable);
        tableCard.add(new JScrollPane(prescriptionTable), BorderLayout.CENTER);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    private JPanel prescriptionActions() {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.setOpaque(false);
        JButton dispense = button("Dispense / Continue", AppTheme.SUCCESS);
        JButton reject = button("Reject", AppTheme.DANGER);
        JButton refresh = secondaryButton("Refresh");
        dispense.addActionListener(event -> dispenseSelected());
        reject.addActionListener(event -> rejectSelected());
        refresh.addActionListener(event -> refreshAll());
        actions.add(dispense);
        actions.add(reject);
        actions.add(refresh);
        return actions;
    }

    private JPanel buildInventoryTab() {
        JPanel panel = new JPanel(new BorderLayout(16, 16));
        panel.setBackground(AppTheme.BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(22, 24, 24, 24));
        panel.add(sectionHeader("Pharmacy Inventory", "Track medication stock, reorder levels, and availability."), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(16, 16));
        content.setOpaque(false);
        JPanel metrics = new JPanel(new GridLayout(1, 3, 14, 0));
        metrics.setOpaque(false);
        metrics.add(metricCard("MEDICATIONS", medicationCountLabel, "Catalogued medicines", AppTheme.PRIMARY));
        metrics.add(metricCard("LOW STOCK", lowStockLabel, "At or below reorder level", AppTheme.WARNING));
        metrics.add(metricCard("OUT OF STOCK", outOfStockLabel, "Needs immediate attention", AppTheme.DANGER));
        content.add(metrics, BorderLayout.NORTH);

        JPanel tableCard = new JPanel(new BorderLayout(12, 12));
        AppTheme.styleCard(tableCard);
        tableCard.add(tableToolbar("Medication inventory", "Stock levels update immediately after every dispense.",
                inventoryActions()), BorderLayout.NORTH);
        AppTheme.styleTable(inventoryTable);
        tableCard.add(new JScrollPane(inventoryTable), BorderLayout.CENTER);
        content.add(tableCard, BorderLayout.CENTER);
        panel.add(content, BorderLayout.CENTER);
        return panel;
    }

    private JPanel inventoryActions() {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.setOpaque(false);
        JButton addMedication = button("Add Medication", AppTheme.PRIMARY);
        JButton addStock = button("Add Stock", AppTheme.SUCCESS);
        JButton refresh = secondaryButton("Refresh");
        addMedication.addActionListener(event -> addMedication());
        addStock.addActionListener(event -> addStock());
        refresh.addActionListener(event -> refreshAll());
        actions.add(addMedication);
        actions.add(addStock);
        actions.add(refresh);
        return actions;
    }

    private JPanel buildBillingTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(AppTheme.BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        AppTheme.styleTable(invoiceTable);
        panel.add(new JScrollPane(invoiceTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton pay = button("Record Payment", AppTheme.SUCCESS);
        JButton extra = button("Add Service Charge", AppTheme.PRIMARY);
        JButton discount = button("Apply Discount", AppTheme.PRIMARY);
        JButton history = button("Payment History", AppTheme.PRIMARY);
        JButton refresh = button("Refresh", AppTheme.PRIMARY);
        pay.addActionListener(event -> recordPayment());
        extra.addActionListener(event -> addExtraServiceCharge());
        discount.addActionListener(event -> applyDiscount());
        history.addActionListener(event -> showPaymentHistory());
        refresh.addActionListener(event -> refreshAll());
        actions.add(pay);
        actions.add(extra);
        actions.add(discount);
        actions.add(history);
        actions.add(refresh);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private void addMedication() {
        JTextField name = new JTextField();
        JTextField price = new JTextField("0.00");
        JTextField stock = new JTextField("0");
        JTextField threshold = new JTextField("5");
        JPanel form = form("Name", name, "Unit price", price, "Initial stock", stock, "Reorder threshold", threshold);
        if (JOptionPane.showConfirmDialog(this, form, "Add Medication", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        runTask(() -> context.getPharmacyService().addMedication(name.getText(), new BigDecimal(price.getText().trim()),
                Integer.parseInt(stock.getText().trim()), Integer.parseInt(threshold.getText().trim())), result -> refreshAll());
    }

    private void addStock() {
        int row = inventoryTable.getSelectedRow();
        if (row < 0) { showError("Select a medication first."); return; }
        String medicationId = inventoryModel.getValueAt(inventoryTable.convertRowIndexToModel(row), 0).toString();
        String rawQuantity = JOptionPane.showInputDialog(this, "Quantity to add:");
        if (rawQuantity == null) return;
        runTask(() -> context.getPharmacyService().addStock(medicationId, Integer.parseInt(rawQuantity.trim())), result -> refreshAll());
    }

    private void dispenseSelected() {
        int row = prescriptionTable.getSelectedRow();
        if (row < 0) { showError("Select a prescription first."); return; }
        String prescriptionId = prescriptionModel.getValueAt(prescriptionTable.convertRowIndexToModel(row), 0).toString();
        String rawQuantity = JOptionPane.showInputDialog(this,
                "Enter the total quantity requested for this prescription. Use the same value to continue a partial dispense:");
        if (rawQuantity == null) return;
        runTask(() -> context.getPharmacyService().dispensePrescription(prescriptionId, Integer.parseInt(rawQuantity.trim())),
                result -> {
                    JOptionPane.showMessageDialog(this, "Dispense status: " + result.getStatus()
                            + " (" + result.getDispensedQuantity() + "/" + result.getRequestedQuantity() + ")");
                    refreshAll();
                });
    }

    private void rejectSelected() {
        int row = prescriptionTable.getSelectedRow();
        if (row < 0) { showError("Select a prescription first."); return; }
        String prescriptionId = prescriptionModel.getValueAt(prescriptionTable.convertRowIndexToModel(row), 0).toString();
        String rawQuantity = JOptionPane.showInputDialog(this, "Enter the requested quantity to record with this rejection:");
        if (rawQuantity == null) return;
        runTask(() -> context.getPharmacyService().rejectPrescription(prescriptionId, Integer.parseInt(rawQuantity.trim())),
                result -> refreshAll());
    }

    private void recordPayment() {
        int row = invoiceTable.getSelectedRow();
        if (row < 0) { showError("Select an invoice first."); return; }
        String invoiceId = invoiceModel.getValueAt(invoiceTable.convertRowIndexToModel(row), 0).toString();
        JTextField amount = new JTextField();
        JComboBox<String> method = new JComboBox<>(new String[]{"Cash", "Card", "Bank transfer"});
        JPanel form = form("Amount", amount, "Method", method);
        if (JOptionPane.showConfirmDialog(this, form, "Record Payment", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        runTask(() -> context.getBillingService().recordPayment(invoiceId, "PAY-" + UUID.randomUUID(),
                new BigDecimal(amount.getText().trim()), method.getSelectedItem().toString()), result -> {
            JOptionPane.showMessageDialog(this, "Payment recorded: " + result.getAmount());
            refreshAll();
        });
    }

    private void addExtraServiceCharge() {
        String invoiceId = selectedInvoiceId();
        if (invoiceId == null) return;
        JTextField description = new JTextField();
        JTextField amount = new JTextField();
        JPanel form = form("Service", description, "Amount", amount);
        if (JOptionPane.showConfirmDialog(this, form, "Add Service Charge", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        runTask(() -> context.getBillingService().addExtraServiceCharge(invoiceId, "CHG-" + UUID.randomUUID(),
                description.getText(), new BigDecimal(amount.getText().trim())), result -> refreshAll());
    }

    private void applyDiscount() {
        String invoiceId = selectedInvoiceId();
        if (invoiceId == null) return;
        String rawAmount = JOptionPane.showInputDialog(this, "Discount amount:");
        if (rawAmount == null) return;
        runTask(() -> context.getBillingService().applyDiscount(invoiceId, "DISC-" + UUID.randomUUID(),
                "Discount", new BigDecimal(rawAmount.trim())), result -> refreshAll());
    }

    private String selectedInvoiceId() {
        int row = invoiceTable.getSelectedRow();
        if (row < 0) {
            showError("Select an invoice first.");
            return null;
        }
        return invoiceModel.getValueAt(invoiceTable.convertRowIndexToModel(row), 0).toString();
    }

    private void showPaymentHistory() {
        int row = invoiceTable.getSelectedRow();
        if (row < 0) { showError("Select an invoice first."); return; }
        String invoiceId = invoiceModel.getValueAt(invoiceTable.convertRowIndexToModel(row), 0).toString();
        runTask(() -> context.getBillingService().findById(invoiceId), invoice -> {
            if (invoice.getPayments().isEmpty()) {
                JOptionPane.showMessageDialog(this, "No payments recorded.");
                return;
            }
            StringBuilder history = new StringBuilder();
            for (Payment payment : invoice.getPayments()) {
                history.append(payment.getPaymentId()).append(" | ")
                        .append(payment.getPaidAt()).append(" | ")
                        .append(payment.getMethod()).append(" | ")
                        .append(payment.getAmount()).append('\n');
            }
            JOptionPane.showMessageDialog(this, history.toString(), "Payment History", JOptionPane.INFORMATION_MESSAGE);
        });
    }

    private void refreshAll() {
        runTask(() -> new ViewData(
                canUsePharmacy ? context.getPharmacyService().getInventory() : java.util.List.of(),
                canUsePharmacy ? context.getPharmacyService().getPendingPrescriptions() : java.util.List.of(),
                canUseBilling ? context.getBillingService().getAllInvoices() : java.util.List.of(),
                canUsePharmacy ? context.getPharmacyService().getLowStockMedication().size() : 0), data -> {
            inventoryModel.setRowCount(0);
            for (Medication medication : data.inventory) {
                inventoryModel.addRow(new Object[]{medication.getId(), medication.getName(), medication.getUnitPrice(),
                        medication.getStockQuantity(), medication.getReorderThreshold(), medication.isLowStock() ? "LOW" : "OK"});
            }
            prescriptionModel.setRowCount(0);
            for (Prescription prescription : data.prescriptions) {
                Medication medication = findMedication(data.inventory, prescription.getMedicationName());
                String availability = medication == null ? "NOT IN INVENTORY"
                        : medication.getStockQuantity() + (medication.isLowStock() ? " (LOW)" : "");
                prescriptionModel.addRow(new Object[]{prescription.getId(), prescription.getPatientId(),
                        prescription.getMedicationName(), availability, prescription.getDosage(), prescription.getFrequency(),
                        prescription.getDuration(), prescription.getInstructions()});
            }
            invoiceModel.setRowCount(0);
            for (Invoice invoice : data.invoices) {
                invoiceModel.addRow(new Object[]{invoice.getId(), invoice.getPatientId(), invoice.getConsultationId(),
                        invoice.getTotal(), invoice.getAmountPaid(), invoice.getBalance(), invoice.getPaymentStatus()});
            }
            medicationCountLabel.setText(String.valueOf(data.inventory.size()));
            lowStockLabel.setText(String.valueOf(data.lowStockCount));
            long outOfStock = data.inventory.stream().filter(medication -> medication.getStockQuantity() == 0).count();
            outOfStockLabel.setText(String.valueOf(outOfStock));
        });
    }

    private <T> void runTask(Callable<T> operation, Consumer<T> onSuccess) {
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception { return operation.call(); }
            @Override protected void done() {
                try {
                    onSuccess.accept(get());
                } catch (Exception error) {
                    Throwable cause = error.getCause() == null ? error : error.getCause();
                    showError(cause.getMessage() == null ? "The operation failed." : cause.getMessage());
                }
            }
        }.execute();
    }

    private static JPanel form(Object... rows) {
        JPanel panel = new JPanel(new GridLayout(rows.length / 2, 2, 8, 8));
        for (int i = 0; i < rows.length; i += 2) {
            panel.add(new JLabel(rows[i].toString()));
            panel.add((java.awt.Component) rows[i + 1]);
        }
        return panel;
    }

    private JButton button(String text, java.awt.Color color) {
        JButton button = new JButton(text);
        if (color.equals(AppTheme.SUCCESS)) AppTheme.styleSuccessButton(button);
        else if (color.equals(AppTheme.DANGER)) AppTheme.styleDangerButton(button);
        else AppTheme.stylePrimaryButton(button);
        return button;
    }

    private static JButton secondaryButton(String text) {
        JButton button = new JButton(text);
        AppTheme.styleSecondaryButton(button);
        return button;
    }

    private static JPanel sectionHeader(String titleText, String subtitleText) {
        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setOpaque(false);
        JLabel title = new JLabel(titleText);
        JLabel subtitle = new JLabel(subtitleText);
        AppTheme.styleTitleLabel(title);
        AppTheme.styleMutedLabel(subtitle);
        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);
        return header;
    }

    private static JPanel tableToolbar(String titleText, String subtitleText, JPanel actions) {
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);
        JPanel copy = new JPanel(new BorderLayout(0, 2));
        copy.setOpaque(false);
        JLabel title = new JLabel(titleText);
        JLabel subtitle = new JLabel(subtitleText);
        AppTheme.styleHeadingLabel(title);
        AppTheme.styleMutedLabel(subtitle);
        copy.add(title, BorderLayout.NORTH);
        copy.add(subtitle, BorderLayout.SOUTH);
        toolbar.add(copy, BorderLayout.WEST);
        toolbar.add(actions, BorderLayout.EAST);
        return toolbar;
    }

    private static JPanel metricCard(String labelText, JLabel value, String detailText, java.awt.Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        AppTheme.styleCard(card);
        JLabel label = new JLabel(labelText);
        label.setFont(AppTheme.FONT_SMALL.deriveFont(java.awt.Font.BOLD));
        label.setForeground(accent);
        JLabel detail = new JLabel(detailText);
        AppTheme.styleMutedLabel(detail);
        card.add(label, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        card.add(detail, BorderLayout.SOUTH);
        return card;
    }

    private static JLabel metricValue(String text) {
        JLabel value = new JLabel(text);
        value.setFont(AppTheme.FONT_TITLE.deriveFont(28f));
        value.setForeground(AppTheme.TEXT_PRIMARY);
        return value;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Operation failed", JOptionPane.ERROR_MESSAGE);
    }

    private static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    private static Medication findMedication(java.util.List<Medication> inventory, String medicationName) {
        for (Medication medication : inventory) {
            if (medication.getName().equalsIgnoreCase(medicationName.trim())) {
                return medication;
            }
        }
        return null;
    }

    private record ViewData(java.util.List<Medication> inventory,
                            java.util.List<Prescription> prescriptions,
                            java.util.List<Invoice> invoices,
                            int lowStockCount) { }
}
