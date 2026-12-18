package gui;

import gui.LoginScreen;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import javax.swing.SwingUtilities;
import model.Department;
import model.Role;
import model.User;
import app.AppContext;
// TEST ONLY (Member 2): creates a receptionist and 2 doctors, then opens the login screen.
public class TestFrontDeskSetup {

    public static void main(String[] args) {
        AppContext context = new AppContext();

        // Only an Admin may create users and set working hours
        context.getAuthService().login("admin", "admin123", Role.ADMIN);

        if (context.getAuthService().getActiveUsersByRole(Role.RECEPTIONIST).isEmpty()) {
            context.getAuthService().registerNewUser("Reception Test", "reception", "reception123",
                    Role.RECEPTIONIST);
            System.out.println("Created receptionist: reception / reception123");
        }

        if (context.getDoctorService().getAllDoctors().isEmpty()) {
            List<Department> departments = context.getDepartmentService().getActiveDepartments();
            String deptId = departments.get(0).getId();

            User d1 = context.getAuthService().registerNewUser("Ali Mostafa", "doctor1", "doctor123", Role.DOCTOR);
            User d2 = context.getAuthService().registerNewUser("Mona Said", "doctor2", "doctor123", Role.DOCTOR);

            for (User d : new User[]{d1, d2}) {
                context.getDoctorService().updateDoctorProfile(d.getId(), "General Medicine", deptId, 30, 250.0);
                for (DayOfWeek day : DayOfWeek.values()) {
                    context.getDoctorService().setDoctorWorkingHours(d.getId(), day,
                            LocalTime.of(9, 0), LocalTime.of(17, 0));
                }
            }
            System.out.println("Created doctor1 and doctor2 (password doctor123)");
        }

        context.getAuthService().logout();
        SwingUtilities.invokeLater(() -> new LoginScreen(context).setVisible(true));
    }
}