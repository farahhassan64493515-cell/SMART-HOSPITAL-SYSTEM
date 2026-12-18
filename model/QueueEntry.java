package model;

import exception.ValidationException;
import utility.Validator;

import java.io.Serializable;
import java.time.LocalDateTime;

public class QueueEntry implements Identifiable<String>, Serializable {
    private static final long serialVersionUID = 1L;

    private final String tokenNumber;     //  "A-001"
    private final String patientId;       // Links to Patient 
    private final String patientName;     // Display convenience for Live Queue GUI
    private final String appointmentId;   // Links to Appointment 
    private final String doctorId;        // Links to Doctor 
    private final int patientAge;         // Used by AgeBasedStrategy
    private final LocalDateTime arrivalTime; // Used by FifoStrategy & tie-breaking

    private PriorityLevel priority;       // Can be escalated if needed
    private QueueStatus status;           // WAITING -> CALLED -> IN_CONSULTATION -> COMPLETED / NO_SHOW

    public QueueEntry(String tokenNumber,
                      String patientId,
                      String patientName,
                      String appointmentId,
                      String doctorId,
                      PriorityLevel priority,
                      int patientAge,
                      LocalDateTime arrivalTime,
                      QueueStatus status) {
        if (Validator.isEmpty(tokenNumber)) {
            throw new ValidationException("Queue token number cannot be empty.");
        }
        if (Validator.isEmpty(patientId)) {
            throw new ValidationException("Patient ID cannot be empty.");
        }
        if (Validator.isEmpty(patientName)) {
            throw new ValidationException("Patient name cannot be empty.");
        }
        if (Validator.isEmpty(appointmentId)) {
            throw new ValidationException("Appointment ID cannot be empty.");
        }
        if (Validator.isEmpty(doctorId)) {
            throw new ValidationException("Doctor ID cannot be empty.");
        }
        if (priority == null) {
            throw new ValidationException("Priority level cannot be null.");
        }
        if (!Validator.isValidAge(patientAge)) {
            throw new ValidationException("Patient age must be between 0 and 135.");
        }
        if (arrivalTime == null) {
            throw new ValidationException("Arrival time cannot be null.");
        }
        if (status == null) {
            throw new ValidationException("Queue status cannot be null.");
        }

        this.tokenNumber = tokenNumber.trim();
        this.patientId = patientId.trim();
        this.patientName = patientName.trim();
        this.appointmentId = appointmentId.trim();
        this.doctorId = doctorId.trim();
        this.priority = priority;
        this.patientAge = patientAge;
        this.arrivalTime = arrivalTime;
        this.status = status;
    }

    @Override
    public String getId() {
        return tokenNumber;
    }

    public String getTokenNumber() {
        return tokenNumber;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getPatientName() {
        return patientName;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public int getPatientAge() {
        return patientAge;
    }

    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    public PriorityLevel getPriority() {
        return priority;
    }

    public void setPriority(PriorityLevel priority) {
        if (priority == null) {
            throw new ValidationException("Priority level cannot be null.");
        }
        this.priority = priority;
    }

    public QueueStatus getStatus() {
        return status;
    }

    public void setStatus(QueueStatus status) {
        if (status == null) {
            throw new ValidationException("Queue status cannot be null.");
        }
        this.status = status;
    }

    @Override
    public String toString() {
        return String.format("%s | %s (%s) | %s", tokenNumber, patientName, priority, status);
    }
}