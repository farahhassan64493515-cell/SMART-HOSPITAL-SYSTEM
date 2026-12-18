package gui;

import app.AppContext;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerDateModel;
import javax.swing.table.DefaultTableModel;
import model.Appointment;
import model.AppointmentStatus;
import model.Department;
import model.Doctor;
import model.Patient;
import model.PriorityLevel;
import service.IAppointmentService;
import service.IPatientService;

// Member 2 - Appointments screen:
//   Tab 1 "Book & Manage": book a free slot, see the day's appointments, check in / reschedule / cancel / no-show
//   Tab 2 "Weekly Schedule": calendar view (WeeklySchedulePanel)
public class AppointmentPanel extends JPanel {

    private final AppContext context;
    private final IAppointmentService appointmentService;
    private final IPatientService patientService;

    // booking form
    private final JComboBox<Patient> patientCombo = new JComboBox<>();
    private final JComboBox<Department> departmentCombo = new JComboBox<>();
    private final JComboBox<Doctor> doctorCombo = new JComboBox<>();
    private final JSpinner dateSpinner = new JSpinner(new SpinnerDateModel());

    // free slots
    private final DefaultListModel<LocalTime> slotModel = new DefaultListModel<>();
    private final JList<LocalTime> slotList = new JList<>(slotModel);
    private final JLabel occupiedLabel = new JLabel(" ");

    // day appointments
    private final JLabel dayTitle = new JLabel();
    private final DefaultTableModel dayModel = new DefaultTableModel(
            new String[]{"ID", "Time", "Patient", "Doctor", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };
    private final JTable dayTable = new JTable(dayModel);

    private WeeklySchedulePanel weeklyPanel;

    public AppointmentPanel(AppContext context) {
        this.context = context;
        this.appointmentService = context.getAppointmentService();
        this.patientService = context.getPatientService();
        buildUi();
        loadCombos();
        refreshAll();
    }

    // ================================================================== UI

    private void buildUi() {
        setLayout(new BorderLayout());
        setBackground(AppTheme.BG_MAIN);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(AppTheme.FONT_BUTTON);
        tabs.addTab("Book & Manage", buildBookingTab());
        weeklyPanel = new WeeklySchedulePanel(context);
        tabs.addTab("Weekly Schedule", weeklyPanel);
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() == weeklyPanel) {
                weeklyPanel.refresh(); // show the latest bookings
            }
        });
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildBookingTab() {
        JPanel tab = new JPanel(new BorderLayout(0, AppTheme.PADDING_SMALL));
        tab.setBackground(AppTheme.BG_MAIN);
        tab.setBorder(BorderFactory.createEmptyBorder(AppTheme.PADDING_SMALL, AppTheme.PADDING_SMALL,
                AppTheme.PADDING_SMALL, AppTheme.PADDING_SMALL));

        // ---- top: booking form
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        AppTheme.styleCard(form);
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd"));
        dateSpinner.setValue(new Date());
        patientCombo.setRenderer(textRenderer(v -> v == null ? "-- Select patient --" : v.toString()));
        departmentCombo.setRenderer(textRenderer(v -> v == null ? "All departments" : ((Department) v).getName()));
        doctorCombo.setRenderer(textRenderer(v -> v == null ? "Any doctor in department"
                : "Dr. " + ((Doctor) v).getName() + " (" + ((Doctor) v).getSpecialty() + ")"));

        JButton showSlotsBtn = new JButton("Show Free Slots");
        AppTheme.stylePrimaryButton(showSlotsBtn);
        form.add(label("Patient:"));
        form.add(patientCombo);
        form.add(label("Department:"));
        form.add(departmentCombo);
        form.add(label("Doctor:"));
        form.add(doctorCombo);
        form.add(label("Date:"));
        form.add(dateSpinner);
        form.add(showSlotsBtn);

        // ---- left: free slots
        JPanel slotsCard = new JPanel(new BorderLayout(0, 6));
        AppTheme.styleCard(slotsCard);
        JLabel slotsTitle = new JLabel("Free slots");
        AppTheme.styleHeadingLabel(slotsTitle);
        slotList.setFont(AppTheme.FONT_BODY);
        slotList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        AppTheme.styleMutedLabel(occupiedLabel);
        JButton bookBtn = new JButton("Book Selected Slot");
        AppTheme.styleSuccessButton(bookBtn);
        JPanel slotsBottom = new JPanel(new BorderLayout(0, 6));
        slotsBottom.setOpaque(false);
        slotsBottom.add(occupiedLabel, BorderLayout.NORTH);
        slotsBottom.add(bookBtn, BorderLayout.SOUTH);
        slotsCard.add(slotsTitle, BorderLayout.NORTH);
        slotsCard.add(new JScrollPane(slotList), BorderLayout.CENTER);
        slotsCard.add(slotsBottom, BorderLayout.SOUTH);

        // ---- right: appointments of the selected day
        JPanel dayCard = new JPanel(new BorderLayout(0, 6));
        AppTheme.styleCard(dayCard);
        AppTheme.styleHeadingLabel(dayTitle);
        AppTheme.styleTable(dayTable);
        dayTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane dayScroll = new JScrollPane(dayTable);
        dayScroll.getViewport().setBackground(AppTheme.BG_CARD);

        JButton checkInBtn = new JButton("Check In");
        JButton rescheduleBtn = new JButton("Reschedule");
        JButton cancelBtn = new JButton("Cancel");
        JButton noShowBtn = new JButton("No-Show");
        AppTheme.stylePrimaryButton(checkInBtn);
        AppTheme.styleSecondaryButton(rescheduleBtn);
        AppTheme.styleDangerButton(cancelBtn);
        AppTheme.styleSecondaryButton(noShowBtn);
        JPanel dayButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        dayButtons.setOpaque(false);
        dayButtons.add(checkInBtn);
        dayButtons.add(rescheduleBtn);
        dayButtons.add(noShowBtn);
        dayButtons.add(cancelBtn);

        dayCard.add(dayTitle, BorderLayout.NORTH);
        dayCard.add(dayScroll, BorderLayout.CENTER);
        dayCard.add(dayButtons, BorderLayout.SOUTH);

        JPanel center = new JPanel(new BorderLayout(AppTheme.PADDING_SMALL, 0));
        center.setOpaque(false);
        slotsCard.setPreferredSize(new java.awt.Dimension(240, 100));
        center.add(slotsCard, BorderLayout.WEST);
        center.add(dayCard, BorderLayout.CENTER);

        tab.add(form, BorderLayout.NORTH);
        tab.add(center, BorderLayout.CENTER);

        // ---- actions
        showSlotsBtn.addActionListener(e -> refreshAll());
        departmentCombo.addActionListener(e -> reloadDoctors());
        doctorCombo.addActionListener(e -> refreshAll());
        dateSpinner.addChangeListener(e -> refreshAll());
        bookBtn.addActionListener(e -> bookSelectedSlot());
        checkInBtn.addActionListener(e -> checkInSelected());
        rescheduleBtn.addActionListener(e -> rescheduleSelected());
        cancelBtn.addActionListener(e -> cancelSelected());
        noShowBtn.addActionListener(e -> noShowSelected());
        return tab;
    }

    // ================================================================== data loading

    private void loadCombos() {
        patientCombo.removeAllItems();
        patientCombo.addItem(null);
        for (Patient p : patientService.getAllPatients()) {
            patientCombo.addItem(p);
        }

        // Departments that have at least one active doctor
        departmentCombo.removeAllItems();
        departmentCombo.addItem(null);
        Set<String> deptIds = new LinkedHashSet<>();
        for (Doctor d : context.getDoctorService().getActiveDoctors()) {
            deptIds.add(d.getDepartmentId());
        }
        for (String id : deptIds) {
            try {
                departmentCombo.addItem(context.getDepartmentService().getDepartmentById(id));
            } catch (RuntimeException ignored) {
                // doctor points to a department that no longer exists: skip it
            }
        }
        reloadDoctors();
    }

    private void reloadDoctors() {
        Department dept = (Department) departmentCombo.getSelectedItem();
        doctorCombo.removeAllItems();
        if (dept != null) {
            doctorCombo.addItem(null); // "Any doctor in department"
        }
        for (Doctor d : context.getDoctorService().getActiveDoctors()) {
            if (dept == null || dept.getId().equals(d.getDepartmentId())) {
                doctorCombo.addItem(d);
            }
        }
        refreshAll();
    }

    private void refreshAll() {
        refreshSlots();
        refreshDayTable();
    }

    private void refreshSlots() {
        slotModel.clear();
        occupiedLabel.setText(" ");
        LocalDate date = selectedDate();
        Doctor doctor = (Doctor) doctorCombo.getSelectedItem();
        Department dept = (Department) departmentCombo.getSelectedItem();
        try {
            if (doctor != null) {
                for (LocalTime t : appointmentService.getFreeSlots(doctor.getId(), date)) {
                    slotModel.addElement(t);
                }
                List<LocalTime> occupied = appointmentService.getOccupiedSlots(doctor.getId(), date);
                occupiedLabel.setText(occupied.isEmpty() ? "No booked slots yet." : "Booked: " + occupied);
            } else if (dept != null) {
                // "Any doctor": show a slot if at least one doctor in the department is free then
                Set<LocalTime> union = new TreeSet<>();
                for (Doctor d : context.getDoctorService().getDoctorsByDepartment(dept.getId())) {
                    if (d.getActiveStatus()) {
                        union.addAll(appointmentService.getFreeSlots(d.getId(), date));
                    }
                }
                for (LocalTime t : union) {
                    slotModel.addElement(t);
                }
                occupiedLabel.setText("Slots where any " + dept.getName() + " doctor is free.");
            }
            if (slotModel.isEmpty() && (doctor != null || dept != null)) {
                occupiedLabel.setText("<html>No free slots on " + date
                        + ".<br>The doctor may not work this day.</html>");
            }
        } catch (RuntimeException ex) {
            occupiedLabel.setText(ex.getMessage());
        }
    }

    private void refreshDayTable() {
        LocalDate date = selectedDate();
        Doctor doctor = (Doctor) doctorCombo.getSelectedItem();
        List<Appointment> list = doctor != null
                ? appointmentService.getDoctorSchedule(doctor.getId(), date)
                : appointmentService.getDailySchedule(date);
        dayTitle.setText("Appointments on " + date + (doctor != null ? "  -  Dr. " + doctor.getName() : ""));
        dayModel.setRowCount(0);
        for (Appointment a : list) {
            dayModel.addRow(new Object[]{a.getAppointmentId(), a.getStartTime() + " - " + a.getEndTime(),
                patientName(a.getPatientId()), "Dr. " + doctorName(a.getDoctorId()), a.getStatus()});
        }
    }

    // ================================================================== actions

    private void bookSelectedSlot() {
        Patient patient = (Patient) patientCombo.getSelectedItem();
        Doctor doctor = (Doctor) doctorCombo.getSelectedItem();
        Department dept = (Department) departmentCombo.getSelectedItem();
        LocalTime slot = slotList.getSelectedValue();
        if (patient == null) {
            showError("Please select a patient.");
            return;
        }
        if (slot == null) {
            showError("Please select a free slot from the list.");
            return;
        }
        try {
            Appointment a = (doctor != null)
                    ? appointmentService.bookAppointment(patient.getPatientId(), doctor.getId(), selectedDate(), slot)
                    : appointmentService.bookByDepartment(patient.getPatientId(), dept.getId(), selectedDate(), slot);
            JOptionPane.showMessageDialog(this, "Booked " + a.getAppointmentId() + " for " + patient.getName()
                    + " with Dr. " + doctorName(a.getDoctorId()) + "\n" + a.getAppointmentDate() + " at "
                    + a.getStartTime(), "Appointment booked", JOptionPane.INFORMATION_MESSAGE);
            refreshAll();
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
            refreshAll(); // the slot may have just been taken
        }
    }

    // Front desk check-in: appointment -> CHECKED_IN, then hand off to Member 3's queue
    private void checkInSelected() {
        Appointment a = selectedAppointment();
        if (a == null) {
            return;
        }
        if (a.getStatus() != AppointmentStatus.BOOKED) {
            showError("Only BOOKED appointments can be checked in (this one is " + a.getStatus() + ").");
            return;
        }
        try {
            Patient p = patientService.getPatientById(a.getPatientId());
            PriorityLevel suggested = p.getAge() >= 65 ? PriorityLevel.ELDERLY : PriorityLevel.NORMAL;
            PriorityLevel priority = (PriorityLevel) JOptionPane.showInputDialog(this,
                    "Priority for " + p.getName() + " (age " + p.getAge() + "):", "Check In",
                    JOptionPane.QUESTION_MESSAGE, null, PriorityLevel.values(), suggested);
            if (priority == null) {
                return; // receptionist pressed Cancel
            }
            appointmentService.checkIn(a.getAppointmentId());
            var entry = context.getQueueService().checkIn(p.getPatientId(), p.getName(),
                    a.getAppointmentId(), a.getDoctorId(), priority, p.getAge());
            JOptionPane.showMessageDialog(this, p.getName() + " is checked in.\nQueue token: " + entry.getId(),
                    "Checked in", JOptionPane.INFORMATION_MESSAGE);
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
        refreshAll();
    }

    private void rescheduleSelected() {
        Appointment a = selectedAppointment();
        if (a == null) {
            return;
        }
        if (a.getStatus() != AppointmentStatus.BOOKED) {
            showError("Only BOOKED appointments can be rescheduled (this one is " + a.getStatus() + ").");
            return;
        }
        // Step 1: pick a new date
        JSpinner newDate = new JSpinner(new SpinnerDateModel());
        newDate.setEditor(new JSpinner.DateEditor(newDate, "yyyy-MM-dd"));
        newDate.setValue(PatientPanel.toDate(a.getAppointmentDate()));
        JPanel datePanel = new JPanel(new GridLayout(2, 1, 0, 6));
        datePanel.add(new JLabel("New date for " + a.getAppointmentId() + ":"));
        datePanel.add(newDate);
        if (JOptionPane.showConfirmDialog(this, datePanel, "Reschedule", JOptionPane.OK_CANCEL_OPTION)
                != JOptionPane.OK_OPTION) {
            return;
        }
        LocalDate date = PatientPanel.toLocalDate((Date) newDate.getValue());

        // Step 2: pick one of the doctor's free slots on that date
        try {
            List<LocalTime> free = appointmentService.getFreeSlots(a.getDoctorId(), date);
            if (free.isEmpty()) {
                showError("Dr. " + doctorName(a.getDoctorId()) + " has no free slots on " + date + ".");
                return;
            }
            LocalTime slot = (LocalTime) JOptionPane.showInputDialog(this, "Free slots on " + date + ":",
                    "Reschedule", JOptionPane.QUESTION_MESSAGE, null, free.toArray(), free.get(0));
            if (slot == null) {
                return;
            }
            Appointment updated = appointmentService.rescheduleAppointment(a.getAppointmentId(), date, slot);
            JOptionPane.showMessageDialog(this, "Moved to " + updated.getAppointmentDate() + " at "
                    + updated.getStartTime(), "Rescheduled", JOptionPane.INFORMATION_MESSAGE);
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
        refreshAll();
    }

    private void cancelSelected() {
        Appointment a = selectedAppointment();
        if (a == null) {
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this, "Cancel appointment " + a.getAppointmentId() + " for "
                + patientName(a.getPatientId()) + "?", "Cancel appointment", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            appointmentService.cancelAppointment(a.getAppointmentId()); // State pattern decides if allowed
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
        refreshAll();
    }

    private void noShowSelected() {
        Appointment a = selectedAppointment();
        if (a == null) {
            return;
        }
        try {
            appointmentService.updateStatus(a.getAppointmentId(), AppointmentStatus.NO_SHOW);
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
        refreshAll();
    }

    // ================================================================== helpers

    private Appointment selectedAppointment() {
        int row = dayTable.getSelectedRow();
        if (row < 0) {
            showError("Please select an appointment from the table.");
            return null;
        }
        return appointmentService.getAppointmentById((String) dayModel.getValueAt(row, 0));
    }

    private LocalDate selectedDate() {
        return PatientPanel.toLocalDate((Date) dateSpinner.getValue());
    }

    private String patientName(String id) {
        try {
            return patientService.getPatientById(id).getName();
        } catch (RuntimeException ex) {
            return id;
        }
    }

    private String doctorName(String id) {
        try {
            return context.getDoctorService().getDoctorById(id).getName();
        } catch (RuntimeException ex) {
            return id;
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(AppTheme.FONT_BODY);
        return l;
    }

    // Renderer that turns a combo item into text (avoids relying on toString())
    private static DefaultListCellRenderer textRenderer(java.util.function.Function<Object, String> toText) {
        return new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean selected, boolean focus) {
                return super.getListCellRendererComponent(list, toText.apply(value), index, selected, focus);
            }
        };
    }
}