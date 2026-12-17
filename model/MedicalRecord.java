package model;

import exception.ValidationException;
import utility.Validator;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MedicalRecord implements Identifiable<String>, Serializable {
    private static final long serialVersionUID = 1L;

    private final String recordId;        // e.g., "MR-101"
    private final String patientId;       // Links to Patient (Member 2)
    private final String appointmentId;   // Links to Appointment (Member 2)
    private final String doctorId;        // Links to Doctor (Member 1)
    private final LocalDateTime visitDate;

    private String symptoms;
    private String bloodPressure;         // e.g., "120/80 mmHg"
    private String heartRate;             // e.g., "76 bpm"
    private String temperature;           // e.g., "36.6 C"
    private String oxygenLevel;           // e.g., "98%"
    private String diagnosis;
    private String notes;
    private final List<String> requestedTests = new ArrayList<>();

    public MedicalRecord(String recordId,
                         String patientId,
                         String appointmentId,
                         String doctorId,
                         LocalDateTime visitDate,
                         String symptoms,
                         String bloodPressure,
                         String heartRate,
                         String temperature,
                         String oxygenLevel,
                         String diagnosis,
                         String notes,
                         List<String> requestedTests) {
        if (Validator.isEmpty(recordId)) {
            throw new ValidationException("Medical record ID cannot be empty.");
        }
        if (Validator.isEmpty(patientId)) {
            throw new ValidationException("Patient ID cannot be empty.");
        }
        if (Validator.isEmpty(appointmentId)) {
            throw new ValidationException("Appointment ID cannot be empty.");
        }
        if (Validator.isEmpty(doctorId)) {
            throw new ValidationException("Doctor ID cannot be empty.");
        }
        if (visitDate == null) {
            throw new ValidationException("Visit date cannot be null.");
        }
        if (Validator.isEmpty(diagnosis)) {
            throw new ValidationException("Diagnosis cannot be empty.");
        }

        this.recordId = recordId.trim();
        this.patientId = patientId.trim();
        this.appointmentId = appointmentId.trim();
        this.doctorId = doctorId.trim();
        this.visitDate = visitDate;
        this.symptoms = (symptoms == null) ? "" : symptoms.trim();
        this.bloodPressure = (bloodPressure == null) ? "" : bloodPressure.trim();
        this.heartRate = (heartRate == null) ? "" : heartRate.trim();
        this.temperature = (temperature == null) ? "" : temperature.trim();
        this.oxygenLevel = (oxygenLevel == null) ? "" : oxygenLevel.trim();
        this.diagnosis = diagnosis.trim();
        this.notes = (notes == null) ? "" : notes.trim();

        if (requestedTests != null) {
            for (String test : requestedTests) {
                if (!Validator.isEmpty(test)) {
                    this.requestedTests.add(test.trim());
                }
            }
        }
    }

    @Override
    public String getId() {
        return recordId;
    }

    public String getRecordId() {
        return recordId;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public LocalDateTime getVisitDate() {
        return visitDate;
    }

    public String getSymptoms() {
        return symptoms;
    }

    public void setSymptoms(String symptoms) {
        this.symptoms = (symptoms == null) ? "" : symptoms.trim();
    }

    public String getBloodPressure() {
        return bloodPressure;
    }

    public void setBloodPressure(String bloodPressure) {
        this.bloodPressure = (bloodPressure == null) ? "" : bloodPressure.trim();
    }

    public String getHeartRate() {
        return heartRate;
    }

    public void setHeartRate(String heartRate) {
        this.heartRate = (heartRate == null) ? "" : heartRate.trim();
    }

    public String getTemperature() {
        return temperature;
    }

    public void setTemperature(String temperature) {
        this.temperature = (temperature == null) ? "" : temperature.trim();
    }

    public String getOxygenLevel() {
        return oxygenLevel;
    }

    public void setOxygenLevel(String oxygenLevel) {
        this.oxygenLevel = (oxygenLevel == null) ? "" : oxygenLevel.trim();
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        if (Validator.isEmpty(diagnosis)) {
            throw new ValidationException("Diagnosis cannot be empty.");
        }
        this.diagnosis = diagnosis.trim();
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = (notes == null) ? "" : notes.trim();
    }

    public List<String> getRequestedTests() {
        return Collections.unmodifiableList(new ArrayList<>(requestedTests));
    }

    public void addRequestedTest(String test) {
        if (Validator.isEmpty(test)) {
            throw new ValidationException("Test name cannot be empty.");
        }
        requestedTests.add(test.trim());
    }

    @Override
    public String toString() {
        return String.format("%s | Patient: %s | Diagnosis: %s", recordId, patientId, diagnosis);
    }
}