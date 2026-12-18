package service;

public interface AppointmentCompletionHandler {
    void markAppointmentCompleted(String appointmentId, String medicalRecordId);
}