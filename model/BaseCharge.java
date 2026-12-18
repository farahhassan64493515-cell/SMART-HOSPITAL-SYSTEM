package model;

import exception.ValidationException;
import utility.Validator;

import java.math.BigDecimal;

public class BaseCharge implements Charge {
    private static final long serialVersionUID = 1L;

    private final String description;
    private final BigDecimal amount;

    public BaseCharge(String description, BigDecimal amount) {
        if (Validator.isEmpty(description)) {
            throw new ValidationException("Charge description cannot be empty.");
        }
        if (amount == null || amount.signum() < 0) {
            throw new ValidationException("Charge amount cannot be negative or null.");
        }
        this.description = description.trim();
        this.amount = amount;
    }

    @Override
    public String getDescription() { return description; }

    @Override
    public BigDecimal getAmount() { return amount; }
}
