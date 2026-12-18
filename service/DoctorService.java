package service;

import exception.EntityNotFoundException;
import exception.ValidationException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import model.Department;
import model.Doctor;
import model.User;
import model.WorkingHours;
import repository.Repository;
import utility.Validator;

public class DoctorService implements IDoctorService {
    private final Repository<User, String> userRepository;
    private final IDepartmentService departmentService;

    public DoctorService(Repository<User, String> userRepository, IDepartmentService departmentService){
        if(userRepository==null){
            throw new ValidationException("User Repository cannot be null.");
        }
        if(departmentService==null){
            throw new ValidationException("Department Service cannot be null");
        }
        this.userRepository=userRepository;
        this.departmentService=departmentService;
    }

    @Override
    public Doctor getDoctorById(String id){
        if(Validator.isEmpty(id)){
            throw new ValidationException("Doctor ID entered cannot be null or blank.");
        }

        User u = userRepository.findById(id);
        if(u==null || !(u instanceof Doctor)){
            throw new EntityNotFoundException("No doctor found with this ID.");
        }
        return (Doctor)u;
    }

    @Override
    public List<Doctor> getAllDoctors(){
        List<User> allUsers=userRepository.findAll();
        List<Doctor> allDoctors=new ArrayList<>();
        for (User u : allUsers) {
            if (u instanceof Doctor d) {
                allDoctors.add(d);
            }
        }
        return allDoctors;
    }

    @Override
    public List<Doctor> getActiveDoctors(){
        List<Doctor> allDocs=getAllDoctors();
        List<Doctor> activeDocs=new ArrayList<>();
        for (Doctor d : allDocs) {
            if (d.getActiveStatus()) {
                activeDocs.add(d);
            }
        }
        return activeDocs;
    }

    @Override
    public List<Doctor> getDoctorsByDepartment(String depId){
        if(Validator.isEmpty(depId)){
            throw new ValidationException("Department ID entered cannot be null or blank.");
        }
        List<Doctor> activeDocs=getActiveDoctors();
        List<Doctor> deptDocs=new ArrayList<>();
        for (Doctor d : activeDocs) {
            if (d.getDepartmentId().equals(depId)) {
                deptDocs.add(d);
            }
        }
        return deptDocs;
    }

    //return doctor's schedule/working hours on a specific day
    @Override
    public WorkingHours getSchedule(String id, LocalDate date){
        if (date == null) {
            throw new ValidationException("Date cannot be null.");
        }
        Doctor d = getDoctorById(id);
        DayOfWeek day=date.getDayOfWeek();
        return d.getWorkingHours(day);
    }

    @Override
    public List<LocalTime> getAvailableTimeSlots(String id, LocalDate date){
        Doctor d =getDoctorById(id);
        WorkingHours wh = getSchedule(id, date);
        List<LocalTime> slots= new ArrayList<>();
        if(wh == null || !d.getActiveStatus()){
            return slots; //empty list
        }
        LocalTime current = wh.getStartTime();
        while (!current.plusMinutes(d.getSlotDurationMinutes()).isAfter(wh.getEndTime())){
            slots.add(current);
            current=current.plusMinutes(d.getSlotDurationMinutes());
        }
        return slots;
    }

    @Override
    public Doctor updateDoctorProfile(String id, String specialty, String deptId, int slotMins, double fee){
        Doctor d = getDoctorById(id);

        Department dept = departmentService.getDepartmentById(deptId);
        if (!dept.getActiveStatus()) {
            throw new ValidationException("Cannot assign doctor to an inactive department.");
        }

        d.setSpecialty(specialty);
        d.setDepartmentId(deptId);
        d.setSlotDurationMinutes(slotMins);
        d.setConsultationFee(fee);
        userRepository.save(d);
        return d;
    }

    @Override
    public Doctor setDoctorWorkingHours(String id, DayOfWeek day, LocalTime start, LocalTime end){
        Doctor d = getDoctorById(id);
        d.setWorkingHours(day, start, end);
        userRepository.save(d);
        return d;
    }

    @Override
    public Doctor removeDoctorWorkingDay(String id, DayOfWeek day){
        Doctor d = getDoctorById(id);
        d.removeWorkingDay(day);
        userRepository.save(d);
        return d;
    }
}