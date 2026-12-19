package service;

import exception.EntityNotFoundException;
import exception.ValidationException;
import model.MedicalRecord;
import model.Prescription;
import model.QueueEntry;
import model.QueueStatus;
import observer.ConsultationListener;
import repository.Repository;
import utility.IdGenerator;
import utility.Validator;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ConsultationService {
    private final Repository<MedicalRecord, String> recordRepository;
    private final Repository<Prescription, String> prescriptionRepository;
    private final AppointmentCompletionHandler appointmentHandler;
    private final PrescriptionHandOffHandler prescriptionHandler;
    private final List<ConsultationListener> listeners = new ArrayList<>();

    public ConsultationService(Repository<MedicalRecord, String> recordRepository,
                               Repository<Prescription, String> prescriptionRepository,
                               AppointmentCompletionHandler appointmentHandler,
                               PrescriptionHandOffHandler prescriptionHandler) {
        if (recordRepository == null) {
            throw new IllegalArgumentException("Medical record repository cannot be null.");
        }
        if (prescriptionRepository == null) {
            throw new IllegalArgumentException("Prescription repository cannot be null.");
        }
        this.recordRepository = recordRepository;
        this.prescriptionRepository = prescriptionRepository;
        this.appointmentHandler = appointmentHandler;
        this.prescriptionHandler = prescriptionHandler;
    }

    public void addListener(ConsultationListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeListener(ConsultationListener listener) {
        listeners.remove(listener);
    }

    public void startConsultation(QueueEntry entry) {
        if (entry == null) {
            throw new ValidationException("Queue entry cannot be null.");
        }
        if (entry.getStatus() != QueueStatus.CALLED && entry.getStatus() != QueueStatus.WAITING) {
            throw new ValidationException("Only WAITING or CALLED patients can start consultation.");
        }
        entry.setStatus(QueueStatus.IN_CONSULTATION);
    }

    public List<MedicalRecord> getPatientHistory(String patientId) {
        if (Validator.isEmpty(patientId)) {
            throw new ValidationException("Patient ID cannot be empty.");
        }
        String targetId = patientId.trim();
        List<MedicalRecord> history = new ArrayList<>();
        for (MedicalRecord record : recordRepository.findAll()) {
            if (targetId.equals(record.getPatientId())) {
                history.add(record);
            }
        }
        history.sort(Comparator.comparing(MedicalRecord::getVisitDate).reversed());
        return history;
    }

    public MedicalRecord getRecordById(String recordId) {
        if (Validator.isEmpty(recordId)) {
            throw new ValidationException("Medical record ID cannot be empty.");
        }
        MedicalRecord record = recordRepository.findById(recordId.trim());
        if (record == null) {
            throw new EntityNotFoundException("MedicalRecord", recordId.trim());
        }
        return record;
    }

    public ConsultationResult completeConsultation(QueueEntry entry,
                                                 String symptoms,
                                                 String bloodPressure,
                                                 String heartRate,
                                                 String temperature,
                                                 String oxygenLevel,
                                                 String diagnosis,
                                                 String notes,
                                                 List<String> requestedTests,
                                                 String medicationName,
                                                 String dosage,
                                                 String frequency,
                                                 String duration,
                                                 String instructions) {
        if (entry == null) {
            throw new ValidationException("Queue entry cannot be null.");
        }
        if (Validator.isEmpty(diagnosis)) {
            throw new ValidationException("Diagnosis is required to complete a consultation.");
        }

        boolean hasMedication = !Validator.isEmpty(medicationName);
        if (hasMedication && (Validator.isEmpty(dosage)
                || Validator.isEmpty(frequency)
                || Validator.isEmpty(duration))) {
            throw new ValidationException("Dosage, frequency, and duration are required when prescribing medication.");
        }

        LocalDateTime now = LocalDateTime.now();
        String recordId = IdGenerator.generateNextIDFromEntities("MR", recordRepository.findAll());

        MedicalRecord record = new MedicalRecord(
            recordId,
            entry.getPatientId(),
            entry.getAppointmentId(),
            entry.getDoctorId(),
            now,
            symptoms,
            bloodPressure,
            heartRate,
            temperature,
            oxygenLevel,
            diagnosis,
            notes,
            requestedTests
        );

        Prescription prescription = null;
        if (hasMedication) {
            String rxId = IdGenerator.generateNextIDFromEntities("RX", prescriptionRepository.findAll());
            prescription = new Prescription(
                rxId,
                entry.getPatientId(),
                record.getId(),
                entry.getDoctorId(),
                medicationName,
                dosage,
                frequency,
                duration,
                instructions,
                now
            );
        }

        recordRepository.save(record);
        if (prescription != null) {
            prescriptionRepository.save(prescription);
        }

        entry.setStatus(QueueStatus.COMPLETED);

        if (appointmentHandler != null) {
            appointmentHandler.markAppointmentCompleted(entry.getAppointmentId(), record.getId());
        }
        if (prescription != null && prescriptionHandler != null) {
            prescriptionHandler.onPrescriptionIssued(prescription);
        }

        notifyListeners(record, prescription);
        return new ConsultationResult(record, prescription);
    }

    private void notifyListeners(MedicalRecord record, Prescription prescription) {
        for (ConsultationListener listener : listeners) {
            listener.onConsultationCompleted(record, prescription);
        }
    }

    public static class ConsultationResult {
        private final MedicalRecord record;
        private final Prescription prescription;

        public ConsultationResult(MedicalRecord record, Prescription prescription) {
            this.record = record;
            this.prescription = prescription;
        }

        public MedicalRecord getRecord() {
            return record;
        }

        public Prescription getPrescription() {
            return prescription;
        }
    }

    public List<MedicalRecord> getAllRecords() {
        return recordRepository.findAll();
    }
}