package model;

import exception.ValidationException;
import java.time.DayOfWeek;
import java.util.EnumMap;
import java.util.Map;
import utility.Validator;

public class Doctor extends User{
    private static final long serialVersionUID = 1L; //java serialization requirement

    private String specialty;  //clinical specialty
    private String departmentId;
    private int slotDurationMinutes;
    private double consultationFee;

    private final Map<DayOfWeek, WorkingHours> workingSchedule = new EnumMap<>(DayOfWeek.class);

    public Doctor(String id,String name, String username, String password){
        super(id,name,username,password,Role.DOCTOR);

        //assign default values to unset variables
        this.specialty=this.departmentId="unknown";  //no specialty or departmentId set in this constructor
        this.slotDurationMinutes=30;
        this.consultationFee=250.0;
    }

    public Doctor(String id,String name, String username, String password,String specialty,
                    String departmentId, int slotDuration,double fee){
        super(id,name,username,password,Role.DOCTOR);
        setSpecialty(specialty);
        setDepartmentID(departmentId);
        setSlotDurationMinutes(slotDuration);
        setConsultationFee(fee);
    }

    //setters
    public final void setDepartmentID(String id){
        if(Validator.isEmpty(id)){
            throw new ValidationException("Department ID cannot be null or empty.");
        }
        this.departmentId=id;
    }
    public final void setSpecialty(String spec){
        if(Validator.isEmpty(spec)){
            throw new ValidationException("Specialty cannot be null or empty.");
        }
        this.specialty=spec;
    }
    public final void setSlotDurationMinutes(int minutes){
        if(!Validator.isPositiveInteger(minutes)){
            throw new ValidationException("Slot duration in minutes must be a positive integer.");
        }
        this.slotDurationMinutes=minutes;
    }
    public final void setConsultationFee(double fee){
        if(!Validator.isNonNegativeDouble(fee)){
            throw new ValidationException("Consultation fee must be a non-negative double.");
        }
        this.consultationFee=fee;
    }

    //getters
    public String getDepartmentId(){return departmentId;}
    public String getSpecialty(){return specialty;}
    public int getSlotDurationMinutes(){return slotDurationMinutes;}
    public double getConsultationFee(){return consultationFee;}

    public boolean isWorkingOn(DayOfWeek day){  //check if the doctor works on a specific day or not

    }

    public void getWorkingHours(DayOfWeek day){ //return working hours on a speecific day

    }

    public void removeWorkingDay(DayOfWeek day){
        if(workingSchedule.containsKey(day)){
            workingSchedule.remove(day);
        }
        else{
            throw new ValidationException("This day does not exist in the doctor's schedule, so it cannot be removed.");
        }
    }
}
