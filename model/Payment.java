package model;

import exception.ValidationException;
import utility.Validator;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Payment implements Identifiable<String>, Serializable {
    private static final long serialVersionUID = 1L;

    private final String paymentId;
    private final BigDecimal amount;
    private final LocalDateTime paidAt;
    private final String method;

    public Payment(String paymentId, BigDecimal amount, LocalDateTime paidAt, String method) {
        if (Validator.isEmpty(paymentId)) {
            throw new ValidationException("Payment ID cannot be empty.");
        }
        if (amount == null || amount.signum() <= 0) {
            throw new ValidationException("Payment amount must be greater than zero.");
        }
        if (paidAt == null) {
            throw new ValidationException("Payment time cannot be null.");
        }
        if (Validator.isEmpty(method)) {
            throw new ValidationException("Payment method cannot be empty.");
        }
        this.paymentId = paymentId.trim();
        this.amount = amount;
        this.paidAt = paidAt;
        this.method = method.trim();
    }

    @Override
    public String getId() { return paymentId; }

    public String getPaymentId() { return paymentId; }
    public BigDecimal getAmount() { return amount; }
    public LocalDateTime getPaidAt() { return paidAt; }
    public String getMethod() { return method; }
}
