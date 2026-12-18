package model;

import exception.ValidationException;
import utility.Validator;

import java.io.Serializable;
import java.time.LocalDateTime;

/** Tracks fulfillment progress for one prescription. */
public class DispenseRecord implements Identifiable<String>, Serializable {
    private static final long serialVersionUID = 1L;

    private final String dispenseId;
    private final String prescriptionId;
    private final String medicationId;
    private final String medicationName;
    private final int requestedQuantity;
    private final LocalDateTime createdAt;
    private int dispensedQuantity;
    private DispenseStatus status;

    public DispenseRecord(String dispenseId, String prescriptionId,
                          String medicationId, String medicationName,
                          int requestedQuantity, LocalDateTime createdAt) {
        if (Validator.isEmpty(dispenseId) || Validator.isEmpty(prescriptionId)
                || Validator.isEmpty(medicationId) || Validator.isEmpty(medicationName)) {
            throw new ValidationException("Dispense and prescription details are required.");
        }
        if (requestedQuantity <= 0) {
            throw new ValidationException("Requested quantity must be greater than zero.");
        }
        if (createdAt == null) {
            throw new ValidationException("Dispense creation time cannot be null.");
        }

        this.dispenseId = dispenseId.trim();
        this.prescriptionId = prescriptionId.trim();
        this.medicationId = medicationId.trim();
        this.medicationName = medicationName.trim();
        this.requestedQuantity = requestedQuantity;
        this.createdAt = createdAt;
        this.status = DispenseStatus.PENDING;
    }

    @Override
    public String getId() { return dispenseId; }

    public String getDispenseId() { return dispenseId; }
    public String getPrescriptionId() { return prescriptionId; }
    public String getMedicationId() { return medicationId; }
    public String getMedicationName() { return medicationName; }
    public int getRequestedQuantity() { return requestedQuantity; }
    public int getDispensedQuantity() { return dispensedQuantity; }
    public int getRemainingQuantity() { return requestedQuantity - dispensedQuantity; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public DispenseStatus getStatus() { return status; }

    public synchronized DispenseRecord copy() {
        DispenseRecord copy = new DispenseRecord(dispenseId, prescriptionId, medicationId,
                medicationName, requestedQuantity, createdAt);
        if (dispensedQuantity > 0) {
            copy.recordDispensing(dispensedQuantity);
        } else if (status == DispenseStatus.REJECTED) {
            copy.reject();
        }
        return copy;
    }

    public synchronized void recordDispensing(int quantity) {
        if (status == DispenseStatus.REJECTED || status == DispenseStatus.FULFILLED) {
            throw new ValidationException("This dispense request is already closed.");
        }
        if (quantity <= 0 || quantity > getRemainingQuantity()) {
            throw new ValidationException("Dispensed quantity must be positive and no greater than the remaining quantity.");
        }
        dispensedQuantity += quantity;
        status = dispensedQuantity == requestedQuantity
                ? DispenseStatus.FULFILLED : DispenseStatus.PARTIALLY_FULFILLED;
    }

    public synchronized void reject() {
        if (dispensedQuantity > 0 || status == DispenseStatus.FULFILLED) {
            throw new ValidationException("A partially or fully fulfilled request cannot be rejected.");
        }
        status = DispenseStatus.REJECTED;
    }
}
