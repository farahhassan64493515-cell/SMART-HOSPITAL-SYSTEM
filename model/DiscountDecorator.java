package model;

import exception.ValidationException;
import utility.Validator;

import java.math.BigDecimal;

public class DiscountDecorator extends ChargeDecorator {
    private static final long serialVersionUID = 1L;
    private final BigDecimal discount;

    public DiscountDecorator(Charge component, String description, BigDecimal discount) {
        super(component);
        if (Validator.isEmpty(description)) {
            throw new ValidationException("Discount description cannot be empty.");
        }
        if (discount == null || discount.signum() < 0 || discount.compareTo(component.getAmount()) > 0) {
            throw new ValidationException("Discount must be between zero and the charge amount.");
        }
        this.discount = discount;
        this.description = description.trim();
    }

    private final String description;

    @Override
    public String getDescription() {
        return component.getDescription() + " - " + description;
    }

    @Override
    public BigDecimal getAmount() {
        return component.getAmount().subtract(discount);
    }
}
