package model;

import exception.ValidationException;
import utility.Validator;

import java.io.Serializable;
import java.math.BigDecimal;

public class Medication implements Identifiable<String>, Serializable {
    private static final long serialVersionUID = 1L;

    private final String medicationId;
    private final String name;
    private final BigDecimal unitPrice;
    private final int reorderThreshold;
    private int stockQuantity;

    public Medication(String medicationId, String name, BigDecimal unitPrice,
                      int stockQuantity, int reorderThreshold) {
        if (Validator.isEmpty(medicationId)) {
            throw new ValidationException("Medication ID cannot be empty.");
        }
        if (Validator.isEmpty(name)) {
            throw new ValidationException("Medication name cannot be empty.");
        }
        requireNonNegative(unitPrice, "Unit price");
        if (stockQuantity < 0) {
            throw new ValidationException("Stock quantity cannot be negative.");
        }
        if (reorderThreshold < 0) {
            throw new ValidationException("Reorder threshold cannot be negative.");
        }

        this.medicationId = medicationId.trim();
        this.name = name.trim();
        this.unitPrice = unitPrice;
        this.stockQuantity = stockQuantity;
        this.reorderThreshold = reorderThreshold;
    }

    @Override
    public String getId() {
        return medicationId;
    }

    public String getMedicationId() { return medicationId; }
    public String getName() { return name; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public int getStockQuantity() { return stockQuantity; }
    public int getReorderThreshold() { return reorderThreshold; }

    public Medication copy() {
        return new Medication(medicationId, name, unitPrice, stockQuantity, reorderThreshold);
    }

    public boolean isLowStock() {
        return stockQuantity <= reorderThreshold;
    }

    public synchronized void addStock(int quantity) {
        if (quantity <= 0) {
            throw new ValidationException("Stock addition must be greater than zero.");
        }
        stockQuantity = Math.addExact(stockQuantity, quantity);
    }

    public synchronized void dispense(int quantity) {
        if (quantity <= 0) {
            throw new ValidationException("Dispense quantity must be greater than zero.");
        }
        if (quantity > stockQuantity) {
            throw new ValidationException("Insufficient medication stock.");
        }
        stockQuantity -= quantity;
    }

    private static void requireNonNegative(BigDecimal value, String field) {
        if (value == null || value.signum() < 0) {
            throw new ValidationException(field + " cannot be negative or null.");
        }
    }
}
