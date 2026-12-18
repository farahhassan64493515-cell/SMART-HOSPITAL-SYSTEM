package app;

import model.Department;
import model.MedicalRecord;
import model.Prescription;
import model.User;
import repository.FileRepository;
import repository.Repository;
import service.AuthService;
import service.ConsultationService;
import service.DepartmentService;
import service.DoctorService;
import service.IAuthService;
import service.IDepartmentService;
import service.IDoctorService;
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

    // service fields
    private final IAuthService authService;
    private final IDepartmentService departmentService;
    private final IDoctorService doctorService;
    // --- Clinical Flow (Member 3) Services ---
    private final QueueService queueService;
    private final ConsultationService consultationService;

    public AppContext() {
        // initialize repositories
        this.userRepository = new FileRepository<>("data/users.ser");
        this.departmentRepository = new FileRepository<>("data/departments.ser");
        // --- Clinical Flow (Member 3) Repositories ---
        this.medicalRecordRepository = new FileRepository<>("data/medical_records.ser");
        this.prescriptionRepository = new FileRepository<>("data/prescriptions.ser");

        // initialize services
        this.authService = new ProxyAuthService(new AuthService(userRepository));
        this.departmentService = new ProxyDepartmentService(new DepartmentService(departmentRepository));
        this.doctorService = new ProxyDoctorService(new DoctorService(userRepository, departmentService));

        // --- Clinical Flow (Member 3) Services ---
        this.queueService = new QueueService();
        this.consultationService = new ConsultationService(
                medicalRecordRepository,
                prescriptionRepository,
                null, // Wire Member 2's AppointmentCompletionHandler adapter once merged
                null  // Wire Member 4's PrescriptionHandOffHandler adapter once merged
        );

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
}