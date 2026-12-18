package model;

import exception.ValidationException;
import utility.Validator;

import java.math.BigDecimal;

public class ExtraServiceDecorator extends ChargeDecorator {
    private static final long serialVersionUID = 1L;

    private final String service;
    private final BigDecimal amount;

    public ExtraServiceDecorator(Charge component, String service, BigDecimal amount) {
        super(component);
        if (Validator.isEmpty(service)) {
            throw new ValidationException("Extra service description cannot be empty.");
        }
        if (amount == null || amount.signum() < 0) {
            throw new ValidationException("Extra service amount cannot be negative or null.");
        }
        this.service = service.trim();
        this.amount = amount;
    }

    @Override
    public String getDescription() {
        return component.getDescription() + " + " + service;
    }

    @Override
    public BigDecimal getAmount() {
        return component.getAmount().add(amount);
    }
}
