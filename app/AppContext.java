package app;

import model.Appointment;
import model.Department;
import model.DispenseRecord;
import model.Invoice;
import model.MedicalRecord;
import model.Patient;
import model.Prescription;
import model.User;
import model.Medication;
import repository.FileRepository;
import repository.Repository;
import service.AppointmentService;
import service.AuthService;
import service.BillingService;
import service.ConsultationService;
import service.DepartmentService;
import service.DoctorService;
import service.IAppointmentService;
import service.IAuthService;
import service.IDepartmentService;
import service.IDoctorService;
import service.IPatientService;
import service.PatientService;
import service.PharmacyService;
import service.ProxyAuthService;
import service.ProxyBillingService;
import service.ProxyDepartmentService;
import service.ProxyDoctorService;
import service.ProxyPharmacyService;
import service.QueueService;
import service.IPharmacyService;
import service.IBillingService;

public class AppContext {

    // repository fields
    private final Repository<User, String> userRepository;
    private final Repository<Department, String> departmentRepository;

    // --- Front Desk (Member 2) Repositories ---
    private final Repository<Patient, String> patientRepository;
    private final Repository<Appointment, String> appointmentRepository;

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

    // --- Front Desk (Member 2) Services ---
    private final IPatientService patientService;
    private final AppointmentService appointmentService; // concrete type: it is also Member 3's AppointmentCompletionHandler

    // --- Clinical Flow (Member 3) Services ---
    private final QueueService queueService;
    private final ConsultationService consultationService;
    private final IPharmacyService pharmacyService;
    private final IBillingService billingService;

    public AppContext() {
        // initialize repositories
        this.userRepository = new FileRepository<>("data/users.ser");
        this.departmentRepository = new FileRepository<>("data/departments.ser");

        // --- Front Desk (Member 2) Repositories ---
        this.patientRepository = new FileRepository<>("data/patients.ser");
        this.appointmentRepository = new FileRepository<>("data/appointments.ser");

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
        //member 4 services 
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

        // --- Front Desk (Member 2) Services ---
        // created after doctorService because AppointmentService needs it
        this.patientService = new PatientService(patientRepository);
        this.appointmentService = new AppointmentService(appointmentRepository, patientService, doctorService);

        // --- Clinical Flow (Member 3) Services ---
        this.queueService = new QueueService();
        this.consultationService = new ConsultationService(
                medicalRecordRepository,
                prescriptionRepository,
                appointmentService, // Member 2's AppointmentCompletionHandler
                pharmacy // Member 4 receives each saved prescription after consultation completion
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

    // --- Front Desk (Member 2) Getters ---
    public IPatientService getPatientService() {
        return patientService;
    }

    public IAppointmentService getAppointmentService() {
        return appointmentService;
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
