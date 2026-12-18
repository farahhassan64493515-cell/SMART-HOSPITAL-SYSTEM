package app;

import model.Department;
import model.DispenseRecord;
import model.Invoice;
import model.MedicalRecord;
import model.Medication;
import model.Prescription;
import model.User;
import repository.FileRepository;
import repository.Repository;
import service.AuthService;
import service.BillingService;
import service.ConsultationService;
import service.DepartmentService;
import service.DoctorService;
import service.IAuthService;
import service.IDepartmentService;
import service.IDoctorService;
import service.IBillingService;
import service.IPharmacyService;
import service.PharmacyService;
import service.ProxyBillingService;
import service.ProxyPharmacyService;
import service.ProxyAuthService;
import service.ProxyDepartmentService;
import service.ProxyDoctorService;
import service.QueueService;

public class AppContext {
    // repository fields
    private final Repository<User, String> userRepository;
    private final Repository<Department, String> departmentRepository;
    // --- Clinical Flow (Member 3) Repositories ---
    private final Repository<MedicalRecord, String> medicalRecordRepository;
    private final Repository<Prescription, String> prescriptionRepository;
    private final Repository<Medication, String> medicationRepository;
    private final Repository<DispenseRecord, String> dispenseRepository;
    private final Repository<Invoice, String> invoiceRepository;

    // service fields
    private final IAuthService authService;
    private final IDepartmentService departmentService;
    private final IDoctorService doctorService;
    // --- Clinical Flow (Member 3) Services ---
    private final QueueService queueService;
    private final ConsultationService consultationService;
    private final IPharmacyService pharmacyService;
    private final IBillingService billingService;

    public AppContext() {
        // initialize repositories
        this.userRepository = new FileRepository<>("data/users.ser");
        this.departmentRepository = new FileRepository<>("data/departments.ser");
        // --- Clinical Flow (Member 3) Repositories ---
        this.medicalRecordRepository = new FileRepository<>("data/medical_records.ser");
        this.prescriptionRepository = new FileRepository<>("data/prescriptions.ser");
        this.medicationRepository = new FileRepository<>("data/medications.ser");
        this.dispenseRepository = new FileRepository<>("data/dispenses.ser");
        this.invoiceRepository = new FileRepository<>("data/invoices.ser");

        // initialize services
        this.authService = new ProxyAuthService(new AuthService(userRepository));
        this.departmentService = new ProxyDepartmentService(new DepartmentService(departmentRepository));
        this.doctorService = new ProxyDoctorService(new DoctorService(userRepository, departmentService));

        BillingService billing = new BillingService(
                invoiceRepository,
                medicalRecordRepository,
                prescriptionRepository,
                medicationRepository,
                dispenseRepository,
                doctorService
        );
        this.billingService = new ProxyBillingService(billing);
        PharmacyService pharmacy = new PharmacyService(
                medicationRepository,
                prescriptionRepository,
                dispenseRepository,
                billing
        );
        this.pharmacyService = new ProxyPharmacyService(pharmacy);

        // --- Clinical Flow (Member 3) Services ---
        this.queueService = new QueueService();
        this.consultationService = new ConsultationService(
                medicalRecordRepository,
                prescriptionRepository,
                null, // Wire Member 2's AppointmentCompletionHandler adapter once merged
                pharmacy
        );
        consultationService.addListener(billing);

        // defaults
        authService.seedDefaultAdmin();
        departmentService.seedDefaultDepartments();
    }

    public IAuthService getAuthService() {
        return this.authService;
    }

    public IDepartmentService getDepartmentService() {
        return this.departmentService;
    }

    public IDoctorService getDoctorService() {
        return this.doctorService;
    }

    // --- Clinical Flow (Member 3) Getters ---
    public QueueService getQueueService() {
        return queueService;
    }

    public ConsultationService getConsultationService() {
        return consultationService;
    }

    public IPharmacyService getPharmacyService() {
        return pharmacyService;
    }

    public IBillingService getBillingService() {
        return billingService;
    }
}
