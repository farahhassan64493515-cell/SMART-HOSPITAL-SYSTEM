package service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import model.Doctor;
import model.WorkingHours;

public interface IDoctorService {
    Doctor getDoctorById(String id);
    List<Doctor> getAllDoctors();
    List<Doctor> getActiveDoctors();
    List<Doctor> getDoctorsByDepartment(String depId);
    WorkingHours getSchedule(String id, LocalDate date);
    List<LocalTime> getAvailableTimeSlots(String id, LocalDate date);
    Doctor updateDoctorProfile(String id, String specialty, String deptId, int slotMins, double fee);
    Doctor setDoctorWorkingHours(String id, DayOfWeek day, LocalTime start, LocalTime end);
    Doctor removeDoctorWorkingDay(String id, DayOfWeek day);
}