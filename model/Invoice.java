package model;

import exception.ValidationException;
import utility.Validator;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Aggregate root for invoice charges, payments, balance, and payment status. */
public class Invoice implements Identifiable<String>, Serializable {
    private static final long serialVersionUID = 1L;

    private final String invoiceId;
    private final String patientId;
    private final String consultationId;
    private final LocalDateTime createdAt;
    private final List<Charge> charges = new ArrayList<>();
    private final Set<String> chargeIds = new HashSet<>();
    private final Map<String, Integer> chargeIndexes = new LinkedHashMap<>();
    private final List<Payment> payments = new ArrayList<>();
    private final Set<String> paymentIds = new HashSet<>();
    private final Set<String> discountIds = new HashSet<>();

    public Invoice(String invoiceId, String patientId, String consultationId,
                   LocalDateTime createdAt, List<Charge> charges) {
        if (Validator.isEmpty(invoiceId) || Validator.isEmpty(patientId)
                || Validator.isEmpty(consultationId)) {
            throw new ValidationException("Invoice, patient, and consultation IDs are required.");
        }
        if (createdAt == null) {
            throw new ValidationException("Invoice creation time cannot be null.");
        }
        if (charges == null || charges.isEmpty() || hasNullCharge(charges)) {
            throw new ValidationException("An invoice must contain at least one valid charge.");
        }
        this.invoiceId = invoiceId.trim();
        this.patientId = patientId.trim();
        this.consultationId = consultationId.trim();
        this.createdAt = createdAt;
        this.charges.addAll(charges);
        for (int i = 0; i < charges.size(); i++) {
            String chargeId = "INITIAL-" + i;
            this.chargeIds.add(chargeId);
            this.chargeIndexes.put(chargeId, i);
        }
    }

    @Override
    public String getId() { return invoiceId; }

    public String getInvoiceId() { return invoiceId; }
    public String getPatientId() { return patientId; }
    public String getConsultationId() { return consultationId; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public List<Charge> getCharges() {
        return Collections.unmodifiableList(new ArrayList<>(charges));
    }

    public List<Payment> getPayments() {
        return Collections.unmodifiableList(new ArrayList<>(payments));
    }

    public synchronized Invoice copy() {
        Invoice copy = new Invoice(invoiceId, patientId, consultationId, createdAt, charges);
        copy.chargeIds.clear();
        copy.chargeIds.addAll(chargeIds);
        copy.chargeIndexes.clear();
        copy.chargeIndexes.putAll(chargeIndexes);
        copy.payments.addAll(payments);
        copy.paymentIds.addAll(paymentIds);
        copy.discountIds.addAll(discountIds);
        return copy;
    }

    public synchronized void addCharge(String chargeId, Charge charge) {
        if (Validator.isEmpty(chargeId) || charge == null) {
            throw new ValidationException("Charge ID and charge are required.");
        }
        if (chargeIds.contains(chargeId.trim())) {
            return;
        }
        charges.add(charge);
        chargeIds.add(chargeId.trim());
        chargeIndexes.put(chargeId.trim(), charges.size() - 1);
    }

    public synchronized void setCharge(String chargeId, Charge charge) {
        if (Validator.isEmpty(chargeId) || charge == null) {
            throw new ValidationException("Charge ID and charge are required.");
        }
        String normalizedId = chargeId.trim();
        Integer index = chargeIndexes.get(normalizedId);
        if (index == null) {
            addCharge(normalizedId, charge);
        } else {
            charges.set(index, charge);
        }
    }

    public synchronized void applyDiscount(String discountId, String description, BigDecimal amount) {
        if (Validator.isEmpty(discountId) || Validator.isEmpty(description)) {
            throw new ValidationException("Discount ID and description are required.");
        }
        if (discountIds.contains(discountId.trim())) {
            throw new ValidationException("This discount has already been applied.");
        }
        if (charges.isEmpty()) throw new ValidationException("Invoice has no charge to discount.");
        charges.set(0, new DiscountDecorator(charges.get(0), description, amount));
        discountIds.add(discountId.trim());
    }

    public BigDecimal getTotal() {
        return charges.stream().map(Charge::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public synchronized BigDecimal getAmountPaid() {
        return payments.stream().map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public synchronized BigDecimal getBalance() {
        return getTotal().subtract(getAmountPaid());
    }

    public synchronized PaymentStatus getPaymentStatus() {
        BigDecimal paid = getAmountPaid();
        if (paid.signum() == 0) return PaymentStatus.UNPAID;
        if (paid.compareTo(getTotal()) >= 0) return PaymentStatus.PAID;
        return PaymentStatus.PARTIALLY_PAID;
    }

    public synchronized void recordPayment(Payment payment) {
        if (payment == null) {
            throw new ValidationException("Payment cannot be null.");
        }
        if (paymentIds.contains(payment.getPaymentId())) {
            throw new ValidationException("This payment has already been recorded.");
        }
        if (payment.getAmount().compareTo(getBalance()) > 0) {
            throw new ValidationException("Payment cannot exceed the invoice balance.");
        }
        payments.add(payment);
        paymentIds.add(payment.getPaymentId());
    }

    private static boolean hasNullCharge(List<Charge> charges) {
        for (Charge charge : charges) {
            if (charge == null) return true;
        }
        return false;
    }
}
