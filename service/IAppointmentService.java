package service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import model.Appointment;
import model.AppointmentStatus;

//Interface for appointment management 
//The GUI and other members depend on this interface, not on the class (DIP).
public interface IAppointmentService {

    //Booking 
    Appointment bookAppointment(String patientId, String doctorId, LocalDate date, LocalTime startTime);

    // Books with the first active doctor in the department who is free at that time
    Appointment bookByDepartment(String patientId, String departmentId, LocalDate date, LocalTime startTime);

    Appointment rescheduleAppointment(String appointmentId, LocalDate newDate, LocalTime newStartTime);

    Appointment cancelAppointment(String appointmentId);

    //Slots
    List<LocalTime> getFreeSlots(String doctorId, LocalDate date);

    List<LocalTime> getOccupiedSlots(String doctorId, LocalDate date);

    //Status changes (hand-off with Member 3)
    Appointment checkIn(String appointmentId);

    Appointment updateStatus(String appointmentId, AppointmentStatus newStatus);

    //Lookups & schedules
    Appointment getAppointmentById(String appointmentId);

    List<Appointment> getAllAppointments();

    List<Appointment> getAppointmentsByPatient(String patientId);

    List<Appointment> getAppointmentsByDoctor(String doctorId);

    // One doctor's appointments on one day
    List<Appointment> getDoctorSchedule(String doctorId, LocalDate date);

    // All appointments in the hospital on one day
    List<Appointment> getDailySchedule(LocalDate date);

    // 7 days starting from weekStart; doctorId can be null for all doctors
    Map<LocalDate, List<Appointment>> getWeeklySchedule(String doctorId, LocalDate weekStart);
}