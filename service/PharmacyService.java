package service;

import exception.EntityNotFoundException;
import exception.ValidationException;
import model.DispenseRecord;
import model.DispenseStatus;
import model.Medication;
import model.Prescription;
import repository.Repository;
import utility.IdGenerator;
import utility.Validator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.UUID;

public class PharmacyService implements IPharmacyService, PrescriptionHandOffHandler {
    private final Repository<Medication, String> medicationRepository;
    private final Repository<Prescription, String> prescriptionRepository;
    private final Repository<DispenseRecord, String> dispenseRepository;
    private final MedicationChargeHandler medicationChargeHandler;
    private final ConcurrentMap<String, Object> medicationLocks = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, Object> prescriptionLocks = new ConcurrentHashMap<>();
    private final Object idLock = new Object();

    public PharmacyService(Repository<Medication, String> medicationRepository,
                           Repository<Prescription, String> prescriptionRepository,
                           Repository<DispenseRecord, String> dispenseRepository,
                           MedicationChargeHandler medicationChargeHandler) {
        if (medicationRepository == null || prescriptionRepository == null || dispenseRepository == null) {
            throw new IllegalArgumentException("Pharmacy repositories cannot be null.");
        }
        this.medicationRepository = medicationRepository;
        this.prescriptionRepository = prescriptionRepository;
        this.dispenseRepository = dispenseRepository;
        this.medicationChargeHandler = medicationChargeHandler;
    }

    @Override
    public Medication addMedication(String name, BigDecimal unitPrice, int initialStock, int reorderThreshold) {
        if (Validator.isEmpty(name)) throw new ValidationException("Medication name cannot be empty.");
        if (unitPrice == null || unitPrice.signum() < 0) throw new ValidationException("Unit price cannot be negative.");
        if (initialStock < 0 || reorderThreshold < 0) throw new ValidationException("Stock and reorder threshold cannot be negative.");

        synchronized (idLock) {
            for (Medication item : medicationRepository.findAll()) {
                if (item.getName().equalsIgnoreCase(name.trim())) {
                    throw new ValidationException("A medication with this name already exists.");
                }
            }
            String id = IdGenerator.generateNextIDFromEntities("MED", medicationRepository.findAll());
            Medication medication = new Medication(id, name, unitPrice, initialStock, reorderThreshold);
            medicationRepository.save(medication);
            return medication;
        }
    }

    @Override
    public List<Medication> getInventory() {
        List<Medication> items = new ArrayList<>(medicationRepository.findAll());
        items.sort(Comparator.comparing(Medication::getName, String.CASE_INSENSITIVE_ORDER));
        return items;
    }

    @Override
    public List<Medication> getLowStockMedication() {
        List<Medication> lowStock = new ArrayList<>();
        for (Medication medication : getInventory()) {
            if (medication.isLowStock()) lowStock.add(medication);
        }
        return lowStock;
    }

    @Override
    public Medication addStock(String medicationId, int quantity) {
        if (Validator.isEmpty(medicationId)) throw new ValidationException("Medication ID cannot be empty.");
        if (quantity <= 0) throw new ValidationException("Stock addition must be greater than zero.");
        synchronized (medicationLocks.computeIfAbsent(medicationId.trim(), ignored -> new Object())) {
            Medication current = findMedication(medicationId.trim());
            Medication updated = current.copy();
            updated.addStock(quantity);
            medicationRepository.save(updated);
            return updated;
        }
    }

    @Override
    public List<Prescription> getPendingPrescriptions() {
        List<Prescription> pending = new ArrayList<>();
        for (Prescription prescription : prescriptionRepository.findAll()) {
            DispenseRecord record = findRecordByPrescription(prescription.getId());
            if (record == null || record.getStatus() == DispenseStatus.PENDING
                    || record.getStatus() == DispenseStatus.PARTIALLY_FULFILLED) {
                pending.add(prescription);
            }
        }
        pending.sort(Comparator.comparing(Prescription::getCreatedAt));
        return pending;
    }

    @Override
    public DispenseRecord dispensePrescription(String prescriptionId, int requestedQuantity) {
        if (Validator.isEmpty(prescriptionId)) throw new ValidationException("Prescription ID cannot be empty.");
        if (requestedQuantity <= 0) throw new ValidationException("Requested quantity must be greater than zero.");
        Prescription prescription = findPrescription(prescriptionId.trim());
        Medication medication = findMedicationByName(prescription.getMedicationName());

        synchronized (prescriptionLocks.computeIfAbsent(prescription.getId(), ignored -> new Object())) {
            synchronized (medicationLocks.computeIfAbsent(medication.getId(), ignored -> new Object())) {
            medication = findMedication(medication.getId());
            DispenseRecord existing = findRecordByPrescription(prescription.getId());
            if (existing != null && existing.getRequestedQuantity() != requestedQuantity) {
                throw new ValidationException("Use the original requested quantity to continue a partial dispense.");
            }
            if (existing != null && existing.getStatus() == DispenseStatus.REJECTED) {
                throw new ValidationException("This prescription was rejected and cannot be dispensed.");
            }
            if (existing != null && existing.getStatus() == DispenseStatus.FULFILLED) {
                if (medicationChargeHandler != null) {
                    medicationChargeHandler.updateMedicationCharge(existing, medication);
                }
                return existing;
            }

            DispenseRecord updatedRecord = existing == null
                    ? new DispenseRecord(nextDispenseId(), prescription.getId(), medication.getId(),
                            medication.getName(), requestedQuantity, LocalDateTime.now())
                    : existing.copy();
            int quantityToDispense = Math.min(updatedRecord.getRemainingQuantity(), medication.getStockQuantity());
            if (quantityToDispense > 0) {
                Medication updatedMedication = medication.copy();
                updatedMedication.dispense(quantityToDispense);
                updatedRecord.recordDispensing(quantityToDispense);
                medicationRepository.save(updatedMedication);
                try {
                    dispenseRepository.save(updatedRecord);
                } catch (RuntimeException saveFailure) {
                    medicationRepository.save(medication);
                    throw saveFailure;
                }
                medication = updatedMedication;
            } else if (existing == null) {
                dispenseRepository.save(updatedRecord);
            }

            if (medicationChargeHandler != null && updatedRecord.getDispensedQuantity() > 0) {
                medicationChargeHandler.updateMedicationCharge(updatedRecord, medication);
            }
            return updatedRecord;
            }
        }
    }

    @Override
    public DispenseRecord rejectPrescription(String prescriptionId, int requestedQuantity) {
        if (Validator.isEmpty(prescriptionId)) throw new ValidationException("Prescription ID cannot be empty.");
        if (requestedQuantity <= 0) throw new ValidationException("Requested quantity must be greater than zero.");
        Prescription prescription = findPrescription(prescriptionId.trim());
        Medication medication = findOptionalMedicationByName(prescription.getMedicationName());
        String medicationId = medication == null ? "UNLISTED-" + prescription.getMedicationName().trim().toUpperCase() : medication.getId();
        synchronized (prescriptionLocks.computeIfAbsent(prescription.getId(), ignored -> new Object())) {
            synchronized (medicationLocks.computeIfAbsent(medicationId, ignored -> new Object())) {
            DispenseRecord existing = findRecordByPrescription(prescription.getId());
            if (existing != null && existing.getRequestedQuantity() != requestedQuantity) {
                throw new ValidationException("Requested quantity does not match the dispense record.");
            }
            DispenseRecord rejected = existing == null
                    ? new DispenseRecord(nextDispenseId(), prescription.getId(), medicationId,
                            prescription.getMedicationName(), requestedQuantity, LocalDateTime.now())
                    : existing.copy();
            rejected.reject();
            dispenseRepository.save(rejected);
            return rejected;
            }
        }
    }

    @Override
    public List<DispenseRecord> getDispenseHistory() {
        List<DispenseRecord> history = new ArrayList<>(dispenseRepository.findAll());
        history.sort(Comparator.comparing(DispenseRecord::getCreatedAt).reversed());
        return history;
    }

    @Override
    public void onPrescriptionIssued(Prescription prescription) {
        if (prescription == null || !prescriptionRepository.existsById(prescription.getId())) {
            throw new ValidationException("Issued prescription must be saved before hand-off to Pharmacy.");
        }
        // Prescriptions are already persisted by ConsultationService and are queried as the durable pending list.
    }

    private Medication findMedication(String id) {
        Medication medication = medicationRepository.findById(id);
        if (medication == null) throw new EntityNotFoundException("Medication", id);
        return medication;
    }

    private Medication findMedicationByName(String name) {
        Medication medication = findOptionalMedicationByName(name);
        if (medication != null) return medication;
        throw new EntityNotFoundException("Medication matching prescription", name);
    }

    private Medication findOptionalMedicationByName(String name) {
        for (Medication medication : medicationRepository.findAll()) {
            if (medication.getName().equalsIgnoreCase(name.trim())) return medication;
        }
        return null;
    }

    private Prescription findPrescription(String id) {
        Prescription prescription = prescriptionRepository.findById(id);
        if (prescription == null) throw new EntityNotFoundException("Prescription", id);
        return prescription;
    }

    private DispenseRecord findRecordByPrescription(String prescriptionId) {
        for (DispenseRecord record : dispenseRepository.findAll()) {
            if (record.getPrescriptionId().equals(prescriptionId)) return record;
        }
        return null;
    }

    private String nextDispenseId() {
        return "DSP-" + UUID.randomUUID();
    }
}
