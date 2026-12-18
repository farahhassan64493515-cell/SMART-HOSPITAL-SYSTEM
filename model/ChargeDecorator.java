package model;

import exception.ValidationException;

import java.math.BigDecimal;

public abstract class ChargeDecorator implements Charge {
    private static final long serialVersionUID = 1L;

    protected final Charge component;

    protected ChargeDecorator(Charge component) {
        if (component == null) {
            throw new ValidationException("A charge decorator requires a charge.");
        }
        this.component = component;
    }

    @Override
    public String getDescription() { return component.getDescription(); }

    @Override
    public BigDecimal getAmount() { return component.getAmount(); }
}
