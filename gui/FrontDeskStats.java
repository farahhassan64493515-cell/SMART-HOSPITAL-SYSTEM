package gui;

import app.AppContext;
import java.time.LocalDate;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import model.Appointment;
import model.AppointmentStatus;

/**
 * Member 2 - data for the Dashboard and Reports screens.
 * The screens only display; all counting and table-filling happens here (SRP).
 *
 * Dashboard:  registeredPatientsCount(), todaysAppointmentsCount(),
 *             todaysCancellationsCount(), todaysScheduleModel()
 * Reports:    appointmentsSummaryModel()
 */
public final class FrontDeskStats {

    private FrontDeskStats() {} // utility class: only static methods

    // ------------------------------------------------------------------ Dashboard cards

    // "Registered Patients" card
    public static int registeredPatientsCount(AppContext context) {
        return context.getPatientService().getAllPatients().size();
    }

    // "Today's Appointments" card (cancelled ones are not counted here)
    public static int todaysAppointmentsCount(AppContext context) {
        int count = 0;
        for (Appointment a : todays(context)) {
            if (a.getStatus() != AppointmentStatus.CANCELLED) {
                count++;
            }
        }
        return count;
    }

    // "Cancellations" card (today's cancelled appointments)
    public static int todaysCancellationsCount(AppContext context) {
        int count = 0;
        for (Appointment a : todays(context)) {
            if (a.getStatus() == AppointmentStatus.CANCELLED) {
                count++;
            }
        }
        return count;
    }

    // ------------------------------------------------------------------ Dashboard table

    // "Today's Schedule" table: Time, Doctor, Patient, Department, Status
    public static DefaultTableModel todaysScheduleModel(AppContext context) {
        DefaultTableModel model = readOnlyModel("Time", "Doctor", "Patient", "Department", "Status");
        for (Appointment a : todays(context)) {
            model.addRow(new Object[]{
                a.getStartTime() + " - " + a.getEndTime(),
                "Dr. " + doctorName(context, a.getDoctorId()),
                patientName(context, a.getPatientId()),
                departmentName(context, a.getDepartmentId()),
                a.getStatus()
            });
        }
        return model;
    }

    // ------------------------------------------------------------------ Reports

    // "Appointments Summary" report: ID, Patient, Doctor, Date, Time, Status (all appointments)
    public static DefaultTableModel appointmentsSummaryModel(AppContext context) {
        DefaultTableModel model = readOnlyModel("ID", "Patient", "Doctor", "Date", "Time", "Status");
        for (Appointment a : context.getAppointmentService().getAllAppointments()) { // sorted by date, time
            model.addRow(new Object[]{
                a.getAppointmentId(),
                patientName(context, a.getPatientId()),
                "Dr. " + doctorName(context, a.getDoctorId()),
                a.getAppointmentDate(),
                a.getStartTime() + " - " + a.getEndTime(),
                a.getStatus()
            });
        }
        return model;
    }

    // ------------------------------------------------------------------ helpers

    private static List<Appointment> todays(AppContext context) {
        return context.getAppointmentService().getDailySchedule(LocalDate.now()); // sorted by time
    }

    public static String patientName(AppContext context, String id) {
        try {
            return context.getPatientService().getPatientById(id).getName();
        } catch (RuntimeException ex) {
            return id; // patient deleted or missing: show the ID instead
        }
    }

    public static String doctorName(AppContext context, String id) {
        try {
            return context.getDoctorService().getDoctorById(id).getName();
        } catch (RuntimeException ex) {
            return id;
        }
    }

    private static String departmentName(AppContext context, String id) {
        try {
            return context.getDepartmentService().getDepartmentById(id).getName();
        } catch (RuntimeException ex) {
            return id == null ? "-" : id;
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
}
