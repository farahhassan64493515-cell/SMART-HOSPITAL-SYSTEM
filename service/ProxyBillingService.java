package service;

import model.Invoice;
import model.Payment;
import model.Role;
import utility.SessionManager;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/** Restricts billing screens and operations to accountants and administrators. */
public class ProxyBillingService implements IBillingService {
    private final IBillingService delegate;

    public ProxyBillingService(IBillingService delegate) {
        if (delegate == null) throw new IllegalArgumentException("Billing service cannot be null.");
        this.delegate = delegate;
    }

    private void requireBillingRole() {
        SessionManager.requireRole(Role.ADMIN, Role.ACCOUNTANT);
    }

    @Override public Invoice createInvoice(String consultationId) {
        requireBillingRole(); return delegate.createInvoice(consultationId);
    }
    @Override public Invoice createInvoice(String consultationId, BigDecimal discount, Map<String, BigDecimal> extras) {
        requireBillingRole(); return delegate.createInvoice(consultationId, discount, extras);
    }
    @Override public Payment recordPayment(String invoiceId, String paymentId, BigDecimal amount, String method) {
        requireBillingRole(); return delegate.recordPayment(invoiceId, paymentId, amount, method);
    }
    @Override public Invoice addExtraServiceCharge(String invoiceId, String chargeId, String description, BigDecimal amount) {
        requireBillingRole(); return delegate.addExtraServiceCharge(invoiceId, chargeId, description, amount);
    }
    @Override public Invoice applyDiscount(String invoiceId, String discountId, String description, BigDecimal amount) {
        requireBillingRole(); return delegate.applyDiscount(invoiceId, discountId, description, amount);
    }
    @Override public Invoice findById(String invoiceId) {
        requireBillingRole(); return delegate.findById(invoiceId);
    }
    @Override public List<Invoice> findByPatient(String patientId) {
        // Reception needs read-only invoice access for the patient profile; billing mutations remain restricted.
        SessionManager.requireRole(Role.ADMIN, Role.ACCOUNTANT, Role.RECEPTIONIST);
        return delegate.findByPatient(patientId);
    }
    @Override public List<Invoice> getAllInvoices() {
        requireBillingRole(); return delegate.getAllInvoices();
    }
}
