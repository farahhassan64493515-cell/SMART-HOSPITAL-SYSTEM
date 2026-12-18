package service;

import model.Charge;
import model.Invoice;
import model.Payment;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface IBillingService {
    Invoice createInvoice(String consultationId);
    Invoice createInvoice(String consultationId, BigDecimal discount, Map<String, BigDecimal> extraServices);
    Payment recordPayment(String invoiceId, String paymentId, BigDecimal amount, String method);
    Invoice addExtraServiceCharge(String invoiceId, String chargeId, String description, BigDecimal amount);
    Invoice applyDiscount(String invoiceId, String discountId, String description, BigDecimal amount);
    Invoice findById(String invoiceId);
    List<Invoice> findByPatient(String patientId);
    List<Invoice> getAllInvoices();
}
