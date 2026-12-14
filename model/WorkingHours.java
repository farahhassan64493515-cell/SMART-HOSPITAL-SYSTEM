package model;

import exception.ValidationException;
import java.io.Serializable;
import java.time.LocalTime;
import utility.Validator;

//helper class to be used with Doctor class
public class WorkingHours implements Serializable {
    private static final long serialVersionUID = 1L;

    private final LocalTime startTime;
    private final LocalTime endTime;

    public WorkingHours(LocalTime start,LocalTime end){
        if(!Validator.isValidTimeRange(start,end)){
            throw new ValidationException("Start time must be earlier than end time.");
        }
        this.startTime=start;
        this.endTime=end;
    }

    public LocalTime getStartTime(){
        return startTime;
    }
    public LocalTime getEndTime(){
        return endTime;
    }
}
