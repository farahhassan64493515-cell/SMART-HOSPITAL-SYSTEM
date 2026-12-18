package gui;

import app.AppContext;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import model.Appointment;
import model.Doctor;
import model.Patient;
import service.IAppointmentService;

// Member 2 - Weekly Schedule / Calendar view.
// Receptionists can pick any doctor (or all doctors).
// Doctors get it as "My Schedule", locked to their own ID.
public class WeeklySchedulePanel extends JPanel {

    private static final DateTimeFormatter DAY_HEADER = DateTimeFormatter.ofPattern("EEE dd/MM");

    private final AppContext context;
    private final IAppointmentService appointmentService;
    private final String fixedDoctorId; // null = receptionist view with a doctor picker

    private final JComboBox<Doctor> doctorCombo = new JComboBox<>();
    private final JLabel weekLabel = new JLabel();
    private final DefaultTableModel model = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private LocalDate weekStart = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

    // Receptionist version
    public WeeklySchedulePanel(AppContext context) {
        this(context, null);
    }

    // Doctor "My Schedule" version
    public WeeklySchedulePanel(AppContext context, String fixedDoctorId) {
        this.context = context;
        this.appointmentService = context.getAppointmentService();
        this.fixedDoctorId = fixedDoctorId;
        buildUi();
        refresh();
    }

    private void buildUi() {
        setLayout(new BorderLayout(0, AppTheme.PADDING_SMALL));
        setBackground(AppTheme.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(AppTheme.PADDING_SMALL, AppTheme.PADDING_SMALL,
                AppTheme.PADDING_SMALL, AppTheme.PADDING_SMALL));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        AppTheme.styleCard(top);

        if (fixedDoctorId == null) {
            JLabel l = new JLabel("Doctor:");
            l.setFont(AppTheme.FONT_BODY);
            top.add(l);
            doctorCombo.addItem(null); // null = all doctors
            for (Doctor d : context.getDoctorService().getAllDoctors()) {
                doctorCombo.addItem(d);
            }
            doctorCombo.setRenderer(new DefaultListCellRenderer() {
                @Override
                public java.awt.Component getListCellRendererComponent(JList<?> list, Object value,
                        int index, boolean selected, boolean focus) {
                    String text = value == null ? "All doctors" : "Dr. " + ((Doctor) value).getName();
                    return super.getListCellRendererComponent(list, text, index, selected, focus);
                }
            });
            doctorCombo.addActionListener(e -> refresh());
            top.add(doctorCombo);
        }

        JButton prev = new JButton("< Previous week");
        JButton thisWeek = new JButton("This week");
        JButton next = new JButton("Next week >");
        AppTheme.styleSecondaryButton(prev);
        AppTheme.styleSecondaryButton(thisWeek);
        AppTheme.styleSecondaryButton(next);
        AppTheme.styleHeadingLabel(weekLabel);
        top.add(prev);
        top.add(thisWeek);
        top.add(next);
        top.add(weekLabel);

        prev.addActionListener(e -> {
            weekStart = weekStart.minusWeeks(1);
            refresh();
        });
        next.addActionListener(e -> {
            weekStart = weekStart.plusWeeks(1);
            refresh();
        });
        thisWeek.addActionListener(e -> {
            weekStart = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            refresh();
        });

        AppTheme.styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(AppTheme.BG_CARD);

        add(top, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    // Rebuilds the table: one column per day, one row per appointment slot in that day
    public void refresh() {
        String doctorId = fixedDoctorId != null ? fixedDoctorId
                : (doctorCombo.getSelectedItem() == null ? null : ((Doctor) doctorCombo.getSelectedItem()).getId());

        Map<LocalDate, List<Appointment>> week = appointmentService.getWeeklySchedule(doctorId, weekStart);
        weekLabel.setText("   " + weekStart + "  to  " + weekStart.plusDays(6));

        List<String> headers = new ArrayList<>();
        int maxRows = 0;
        for (Map.Entry<LocalDate, List<Appointment>> day : week.entrySet()) {
            headers.add(day.getKey().format(DAY_HEADER));
            maxRows = Math.max(maxRows, day.getValue().size());
        }
        model.setColumnIdentifiers(headers.toArray());
        table.setRowHeight(doctorId == null ? 62 : 46); // taller rows when the doctor name is shown
        model.setRowCount(0);

        for (int row = 0; row < maxRows; row++) {
            Object[] cells = new Object[7];
            int col = 0;
            for (List<Appointment> list : week.values()) {
                if (row < list.size()) {
                    Appointment a = list.get(row);
                    // HTML lets one cell show several lines
                    String text = "<html><b>" + a.getStartTime() + "</b>  " + a.getStatus()
                            + "<br>" + patientName(a.getPatientId());
                    if (doctorId == null) {
                        text += "<br>Dr. " + doctorName(a.getDoctorId());
                    }
                    cells[col] = text + "</html>";
                }
                col++;
            }
            model.addRow(cells);
        }
    }

    private String patientName(String patientId) {
        try {
            Patient p = context.getPatientService().getPatientById(patientId);
            return p.getName();
        } catch (RuntimeException ex) {
            return patientId;
        }
    }

    private String doctorName(String doctorId) {
        try {
            return context.getDoctorService().getDoctorById(doctorId).getName();
        } catch (RuntimeException ex) {
            return doctorId;
        }
    }
}