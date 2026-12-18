
package model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Appointment {

    // Appointment attributes
    private final String appointmentId;
    private final String patientId;
    private final String doctorId;
    private final String departmentId;

    private final LocalDate appointmentDate;
    private final LocalTime startTime;
    private final LocalTime endTime;

    // Current appointment state
    private AppointmentState state;

    // Private constructor
    private Appointment(Builder builder) {
        this.appointmentId = builder.appointmentId;
        this.patientId = builder.patientId;
        this.doctorId = builder.doctorId;
        this.departmentId = builder.departmentId;
        this.appointmentDate = builder.appointmentDate;
        this.startTime = builder.startTime;
        this.endTime = builder.endTime;
        this.state = builder.state;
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

    // State transitions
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

    // Creates a builder containing the current appointment data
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

    // Builder Design Pattern
    public static class Builder {

        private String appointmentId;
        private String patientId;
        private String doctorId;
        private String departmentId;

        private LocalDate appointmentDate;
        private LocalTime startTime;
        private LocalTime endTime;

        private AppointmentState state = new BookedState();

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

        private Builder state(AppointmentState state) {
            this.state = state;
            return this;
        }

        public Appointment build() {
            validate();
            return new Appointment(this);
        }

        private void validate() {

            if (isEmpty(appointmentId) || isEmpty(patientId)) {
                throw new IllegalArgumentException(
                        "Appointment ID and Patient ID are required."
                );
            }

            if (isEmpty(doctorId) && isEmpty(departmentId)) {
                throw new IllegalArgumentException(
                        "A doctor or department must be selected."
                );
            }

            if (appointmentDate == null ||
                startTime == null ||
                endTime == null) {

                throw new IllegalArgumentException(
                        "Appointment date and time are required."
                );
            }

            if (!endTime.isAfter(startTime)) {
                throw new IllegalArgumentException(
                        "End time must be after start time."
                );
            }

            if (state == null) {
                throw new IllegalArgumentException(
                        "Appointment state cannot be null."
                );
            }
        }

        private boolean isEmpty(String value) {
            return value == null || value.isBlank();
        }
    }
}
