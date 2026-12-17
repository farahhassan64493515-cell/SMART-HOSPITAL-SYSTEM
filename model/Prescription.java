package model;

import exception.ValidationException;
import utility.Validator;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Prescription implements Identifiable<String>, Serializable {
    private static final long serialVersionUID = 1L;

    private final String prescriptionId;  // e.g., "RX-101"
    private final String patientId;       // Links to Patient 
    private final String recordId;        // Links to MedicalRecord 
    private final String doctorId;        // Links to Doctor
    private final LocalDateTime createdAt;

    private String medicationName;
    private String dosage;                // e.g., "500mg"
    private String frequency;             // e.g., "Twice daily"
    private String duration;              // e.g., "5 days"
    private String instructions;          // e.g., "After meals"

    public Prescription(String prescriptionId,
                        String patientId,
                        String recordId,
                        String doctorId,
                        String medicationName,
                        String dosage,
                        String frequency,
                        String duration,
                        String instructions,
                        LocalDateTime createdAt) {
        if (Validator.isEmpty(prescriptionId)) {
            throw new ValidationException("Prescription ID cannot be empty.");
        }
        if (Validator.isEmpty(patientId)) {
            throw new ValidationException("Patient ID cannot be empty.");
        }
        if (Validator.isEmpty(recordId)) {
            throw new ValidationException("Medical record ID cannot be empty.");
        }
        if (Validator.isEmpty(doctorId)) {
            throw new ValidationException("Doctor ID cannot be empty.");
        }
        if (Validator.isEmpty(medicationName)) {
            throw new ValidationException("Medication name cannot be empty.");
        }
        if (Validator.isEmpty(dosage)) {
            throw new ValidationException("Dosage cannot be empty.");
        }
        if (Validator.isEmpty(frequency)) {
            throw new ValidationException("Frequency cannot be empty.");
        }
        if (Validator.isEmpty(duration)) {
            throw new ValidationException("Duration cannot be empty.");
        }
        if (createdAt == null) {
            throw new ValidationException("Created timestamp cannot be null.");
        }

        this.prescriptionId = prescriptionId.trim();
        this.patientId = patientId.trim();
        this.recordId = recordId.trim();
        this.doctorId = doctorId.trim();
        this.medicationName = medicationName.trim();
        this.dosage = dosage.trim();
        this.frequency = frequency.trim();
        this.duration = duration.trim();
        this.instructions = (instructions == null) ? "" : instructions.trim();
        this.createdAt = createdAt;
    }

    @Override
    public String getId() {
        return prescriptionId;
    }

    public String getPrescriptionId() {
        return prescriptionId;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getRecordId() {
        return recordId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getMedicationName() {
        return medicationName;
    }

    public void setMedicationName(String medicationName) {
        if (Validator.isEmpty(medicationName)) {
            throw new ValidationException("Medication name cannot be empty.");
        }
        this.medicationName = medicationName.trim();
    }

    public String getDosage() {
        return dosage;
    }

    public void setDosage(String dosage) {
        if (Validator.isEmpty(dosage)) {
            throw new ValidationException("Dosage cannot be empty.");
        }
        this.dosage = dosage.trim();
    }

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(String frequency) {
        if (Validator.isEmpty(frequency)) {
            throw new ValidationException("Frequency cannot be empty.");
        }
        this.frequency = frequency.trim();
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        if (Validator.isEmpty(duration)) {
            throw new ValidationException("Duration cannot be empty.");
        }
        this.duration = duration.trim();
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = (instructions == null) ? "" : instructions.trim();
    }

    @Override
    public String toString() {
        return String.format("%s | %s (%s, %s, %s)",
                prescriptionId, medicationName, dosage, frequency, duration);
    }
}