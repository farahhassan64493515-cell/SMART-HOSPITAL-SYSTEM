package service;

import exception.UnauthorizedAccessException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import model.Doctor;
import model.Role;
import model.WorkingHours;
import utility.SessionManager;

public class ProxyDoctorService implements IDoctorService {
    private final IDoctorService delegate;

    public ProxyDoctorService(IDoctorService delegate) {
        if (delegate == null) {
            throw new IllegalArgumentException("DoctorService delegate cannot be null.");
        }
        this.delegate = delegate;
    }

    @Override
    public Doctor getDoctorById(String id) {
        return delegate.getDoctorById(id);
    }

    @Override
    public List<Doctor> getAllDoctors() {
        return delegate.getAllDoctors();
    }

    @Override
    public List<Doctor> getActiveDoctors() {
        return delegate.getActiveDoctors();
    }

    @Override
    public List<Doctor> getDoctorsByDepartment(String depId) {
        return delegate.getDoctorsByDepartment(depId);
    }

    @Override
    public WorkingHours getSchedule(String id, LocalDate date) {
        return delegate.getSchedule(id, date);
    }

    @Override
    public List<LocalTime> getAvailableTimeSlots(String id, LocalDate date) {
        return delegate.getAvailableTimeSlots(id, date);
    }

    /**
     * @throws UnauthorizedAccessException if the current user is not an ADMIN
     */
    @Override
    public Doctor updateDoctorProfile(String id, String specialty, String deptId, int slotMins, double fee) {
        //only admin is allowed to update doctor profile
        SessionManager.requireRole(Role.ADMIN); //return excpetion if currently logged-in user is not an admin
        return delegate.updateDoctorProfile(id, specialty, deptId, slotMins, fee);
    }

    /**
     * @throws UnauthorizedAccessException if the current user is not an ADMIN
     */
    @Override
    public Doctor setDoctorWorkingHours(String id, DayOfWeek day, LocalTime start, LocalTime end) {
        //only admin is allowed to set working hours
        SessionManager.requireRole(Role.ADMIN); //return excpetion if currently logged-in user is not an admin
        return delegate.setDoctorWorkingHours(id, day, start, end);
    }

    /**
     * @throws UnauthorizedAccessException if the current user is not an ADMIN
     */
    @Override
    public Doctor removeDoctorWorkingDay(String id, DayOfWeek day) {
        //only admin is allowed to set working hours
        SessionManager.requireRole(Role.ADMIN); //return excpetion if currently logged-in user is not an admin
        return delegate.removeDoctorWorkingDay(id, day);
    }
}