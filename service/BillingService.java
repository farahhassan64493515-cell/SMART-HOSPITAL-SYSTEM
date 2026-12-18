package service;

import exception.EntityNotFoundException;
import exception.ValidationException;
import model.BaseCharge;
import model.Charge;
import model.DiscountDecorator;
import model.DispenseRecord;
import model.Doctor;
import model.ExtraServiceDecorator;
import model.Invoice;
import model.MedicalRecord;
import model.Medication;
import model.Payment;
import model.Prescription;
import observer.ConsultationListener;
import repository.Repository;
import utility.IdGenerator;
import utility.Validator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class BillingService implements IBillingService, ConsultationListener, MedicationChargeHandler {
    private final Repository<Invoice, String> invoiceRepository;
    private final Repository<MedicalRecord, String> recordRepository;
    private final Repository<Prescription, String> prescriptionRepository;
    private final Repository<Medication, String> medicationRepository;
    private final Repository<DispenseRecord, String> dispenseRepository;
    private final IDoctorService doctorService;
    private final ConcurrentMap<String, Object> invoiceLocks = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, Object> consultationLocks = new ConcurrentHashMap<>();
    private final Object idLock = new Object();

    public BillingService(Repository<Invoice, String> invoiceRepository,
                          Repository<MedicalRecord, String> recordRepository,
                          Repository<Prescription, String> prescriptionRepository,
                          Repository<Medication, String> medicationRepository,
                          Repository<DispenseRecord, String> dispenseRepository,
                          IDoctorService doctorService) {
        if (invoiceRepository == null || recordRepository == null || prescriptionRepository == null
                || medicationRepository == null || dispenseRepository == null || doctorService == null) {
            throw new IllegalArgumentException("Billing dependencies cannot be null.");
        }
        this.invoiceRepository = invoiceRepository;
        this.recordRepository = recordRepository;
        this.prescriptionRepository = prescriptionRepository;
        this.medicationRepository = medicationRepository;
        this.dispenseRepository = dispenseRepository;
        this.doctorService = doctorService;
    }

    @Override
    public Invoice createInvoice(String consultationId) {
        return createInvoice(consultationId, BigDecimal.ZERO, Map.of());
    }

    @Override
    public Invoice createInvoice(String consultationId, BigDecimal discount,
                                 Map<String, BigDecimal> extraServices) {
        if (Validator.isEmpty(consultationId)) throw new ValidationException("Consultation ID cannot be empty.");
        if (discount == null || discount.signum() < 0) throw new ValidationException("Discount cannot be negative.");
        if (extraServices == null) throw new ValidationException("Extra services cannot be null.");

        synchronized (consultationLocks.computeIfAbsent(consultationId.trim(), ignored -> new Object())) {
            Invoice existing = findByConsultation(consultationId.trim());
            if (existing != null) return existing;

            MedicalRecord record = recordRepository.findById(consultationId.trim());
            if (record == null) throw new EntityNotFoundException("MedicalRecord", consultationId.trim());
            Doctor doctor = doctorService.getDoctorById(record.getDoctorId());
            BigDecimal fee = BigDecimal.valueOf(doctor.getConsultationFee());
            Charge consultationCharge = new BaseCharge("Consultation fee", fee);
            if (discount.compareTo(fee) > 0) throw new ValidationException("Discount cannot exceed the consultation fee.");
            if (discount.signum() > 0) {
                consultationCharge = new DiscountDecorator(consultationCharge, "Discount", discount);
            }
            for (Map.Entry<String, BigDecimal> extra : extraServices.entrySet()) {
                consultationCharge = new ExtraServiceDecorator(consultationCharge, extra.getKey(), extra.getValue());
            }

            synchronized (idLock) {
                String invoiceId = IdGenerator.generateNextIDFromEntities("INV", invoiceRepository.findAll());
                Invoice invoice = new Invoice(invoiceId, record.getPatientId(), record.getId(),
                        LocalDateTime.now(), List.of(consultationCharge));
                invoiceRepository.save(invoice);
                return invoice;
            }
        }
    }

    @Override
    public Payment recordPayment(String invoiceId, String paymentId, BigDecimal amount, String method) {
        if (Validator.isEmpty(invoiceId)) throw new ValidationException("Invoice ID cannot be empty.");
        if (Validator.isEmpty(paymentId)) throw new ValidationException("Payment ID cannot be empty.");
        synchronized (invoiceLocks.computeIfAbsent(invoiceId.trim(), ignored -> new Object())) {
            Invoice current = findById(invoiceId.trim());
            Invoice updated = current.copy();
            Payment payment = new Payment(paymentId, amount, LocalDateTime.now(), method);
            synchronized (idLock) {
                for (Invoice invoice : invoiceRepository.findAll()) {
                    for (Payment existing : invoice.getPayments()) {
                        if (existing.getPaymentId().equals(paymentId.trim())) {
                            throw new ValidationException("Payment ID has already been used.");
                        }
                    }
                }
                updated.recordPayment(payment);
                invoiceRepository.save(updated);
                return payment;
            }
        }
    }

    @Override
    public Invoice addExtraServiceCharge(String invoiceId, String chargeId, String description, BigDecimal amount) {
        if (Validator.isEmpty(invoiceId) || Validator.isEmpty(chargeId)) {
            throw new ValidationException("Invoice and charge IDs are required.");
        }
        synchronized (invoiceLocks.computeIfAbsent(invoiceId.trim(), ignored -> new Object())) {
            Invoice updated = findById(invoiceId.trim()).copy();
            Charge serviceCharge = new ExtraServiceDecorator(new BaseCharge("Additional service", BigDecimal.ZERO),
                    description, amount);
            updated.addCharge(chargeId, serviceCharge);
            invoiceRepository.save(updated);
            return updated;
        }
    }

    @Override
    public Invoice applyDiscount(String invoiceId, String discountId, String description, BigDecimal amount) {
        if (Validator.isEmpty(invoiceId)) throw new ValidationException("Invoice ID cannot be empty.");
        synchronized (invoiceLocks.computeIfAbsent(invoiceId.trim(), ignored -> new Object())) {
            Invoice updated = findById(invoiceId.trim()).copy();
            updated.applyDiscount(discountId, description, amount);
            invoiceRepository.save(updated);
            return updated;
        }
    }

    @Override
    public Invoice findById(String invoiceId) {
        if (Validator.isEmpty(invoiceId)) throw new ValidationException("Invoice ID cannot be empty.");
        Invoice invoice = invoiceRepository.findById(invoiceId.trim());
        if (invoice == null) throw new EntityNotFoundException("Invoice", invoiceId.trim());
        return invoice;
    }

    @Override
    public List<Invoice> findByPatient(String patientId) {
        if (Validator.isEmpty(patientId)) throw new ValidationException("Patient ID cannot be empty.");
        List<Invoice> results = new ArrayList<>();
        for (Invoice invoice : invoiceRepository.findAll()) {
            if (invoice.getPatientId().equals(patientId.trim())) results.add(invoice);
        }
        results.sort(Comparator.comparing(Invoice::getCreatedAt).reversed());
        return results;
    }

    @Override
    public List<Invoice> getAllInvoices() {
        List<Invoice> invoices = new ArrayList<>(invoiceRepository.findAll());
        invoices.sort(Comparator.comparing(Invoice::getCreatedAt).reversed());
        return invoices;
    }

    @Override
    public void onConsultationCompleted(MedicalRecord record, Prescription prescription) {
        if (record != null) createInvoice(record.getId());
    }

    @Override
    public void updateMedicationCharge(DispenseRecord record, Medication medication) {
        if (record == null || medication == null || record.getDispensedQuantity() <= 0) return;
        Prescription prescription = prescriptionRepository.findById(record.getPrescriptionId());
        if (prescription == null) throw new EntityNotFoundException("Prescription", record.getPrescriptionId());
        Invoice invoice = findByConsultation(prescription.getRecordId());
        if (invoice == null) {
            MedicalRecord medicalRecord = recordRepository.findById(prescription.getRecordId());
            if (medicalRecord == null) throw new EntityNotFoundException("MedicalRecord", prescription.getRecordId());
            invoice = createInvoice(medicalRecord.getId());
        }

        synchronized (invoiceLocks.computeIfAbsent(invoice.getId(), ignored -> new Object())) {
            Invoice updated = findById(invoice.getId()).copy();
            BigDecimal medicationTotal = medication.getUnitPrice()
                    .multiply(BigDecimal.valueOf(record.getDispensedQuantity()));
            updated.setCharge(record.getDispenseId(), new BaseCharge(
                    "Medication: " + medication.getName() + " (" + record.getDispensedQuantity() + ")",
                    medicationTotal));
            invoiceRepository.save(updated);
        }
    }

    private Invoice findByConsultation(String consultationId) {
        for (Invoice invoice : invoiceRepository.findAll()) {
            if (invoice.getConsultationId().equals(consultationId)) return invoice;
        }
        return null;
    }
}
