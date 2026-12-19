package model;

import exception.ValidationException;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;
import utility.Validator;

public class Appointment implements Identifiable<String>, Serializable {

    private static final long serialVersionUID = 1L;

    // Appointment attributes
    private final String appointmentId;
    private final String patientId;
    private final String doctorId;
    private final String departmentId;
    private final LocalDate appointmentDate;
    private final LocalTime startTime;
    private final LocalTime endTime;

    // Current appointment state (State Design Pattern)
    private AppointmentState state;

    // Private constructor: objects are created only through the Builder
    private Appointment(Builder builder) {
        this.appointmentId = builder.appointmentId.trim();
        this.patientId = builder.patientId.trim();
        this.doctorId = builder.doctorId == null ? null : builder.doctorId.trim();
        this.departmentId = builder.departmentId == null ? null : builder.departmentId.trim();
        this.appointmentDate = builder.appointmentDate;
        this.startTime = builder.startTime;
        this.endTime = builder.endTime;
        this.state = builder.state;
    }

    //Required by Identifiable so FileRepository can store appointments by ID
    @Override
    public String getId() {
        return appointmentId;
    }

    // Getters
    public String getAppointmentId() {
        return appointmentId;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public String getDepartmentId() {
        return departmentId;
    }

    public LocalDate getAppointmentDate() {
        return appointmentDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public AppointmentStatus getStatus() {
        return state.getStatus();
    }

    //True while the appointment still holds its slot (used for slot availability)
    public boolean occupiesSlot() {
        AppointmentStatus s = state.getStatus();
        return s != AppointmentStatus.CANCELLED && s != AppointmentStatus.NO_SHOW;
    }

    //State transitions: the current state decides if the move is allowed.
    public void checkIn() {
        state = state.checkIn();
    }

    public void startConsultation() {
        state = state.startConsultation();
    }

    public void complete() {
        state = state.complete();
    }

    public void cancel() {
        state = state.cancel();
    }

    public void markNoShow() {
        state = state.markNoShow();
    }

    //Creates a builder holding this appointment's data (used for rescheduling)
    public Builder toBuilder() {
        return new Builder()
                .appointmentId(appointmentId)
                .patientId(patientId)
                .doctorId(doctorId)
                .departmentId(departmentId)
                .appointmentDate(appointmentDate)
                .startTime(startTime)
                .endTime(endTime)
                .state(state);
    }

    @Override
    public String toString() {
        return appointmentId + " | " + appointmentDate + " " + startTime + "-" + endTime + " | " + getStatus();
    }

    //Builder Design Pattern
    public static class Builder {

        private String appointmentId;
        private String patientId;
        private String doctorId;
        private String departmentId;
        private LocalDate appointmentDate;
        private LocalTime startTime;
        private LocalTime endTime;
        private AppointmentState state = new BookedState(); // every new appointment starts as BOOKED

        public Builder appointmentId(String appointmentId) {
            this.appointmentId = appointmentId;
            return this;
        }

        public Builder patientId(String patientId) {
            this.patientId = patientId;
            return this;
        }

        public Builder doctorId(String doctorId) {
            this.doctorId = doctorId;
            return this;
        }

        public Builder departmentId(String departmentId) {
            this.departmentId = departmentId;
            return this;
        }

        public Builder appointmentDate(LocalDate appointmentDate) {
            this.appointmentDate = appointmentDate;
            return this;
        }

        public Builder startTime(LocalTime startTime) {
            this.startTime = startTime;
            return this;
        }

        public Builder endTime(LocalTime endTime) {
            this.endTime = endTime;
            return this;
        }

        //private: outside code cannot force a state, it must use the transitions
        // don't want to change the state form outside like app.completed()
        private Builder state(AppointmentState state) {
            this.state = state;
            return this;
        }

        //Validates and builds the Appointment object
        public Appointment build() {
            validate();
            return new Appointment(this);
        }

        private void validate() {
            if (Validator.isEmpty(appointmentId)) {
                throw new ValidationException("Appointment ID is required.");
            }
            if (Validator.isEmpty(patientId)) {
                throw new ValidationException("Patient ID is required.");
            }
            if (Validator.isEmpty(doctorId) && Validator.isEmpty(departmentId)) {
                throw new ValidationException("A doctor or department must be selected.");
            }
            if (appointmentDate == null || startTime == null || endTime == null) {
                throw new ValidationException("Appointment date and time are required.");
            }
            if (!endTime.isAfter(startTime)) {
                throw new ValidationException("End time must be after start time.");
            }
            if (state == null) {
                throw new ValidationException("Appointment state cannot be null.");
            }
        }
    }
}
