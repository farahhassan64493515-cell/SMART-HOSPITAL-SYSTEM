package app;

import model.Department;
import model.User;
import repository.FileRepository;
import repository.Repository;
import service.AuthService;
import service.DepartmentService;
import service.DoctorService;

public class AppContext {
    //repository fields
    private final Repository<User, String> userRepository;
    private final Repository<Department, String> departmentRepository;
    //service fields
    private final AuthService authService;
    private final DepartmentService departmentService;
    private final DoctorService doctorService;

    public AppContext(){
        //initialize repositories
        this.userRepository = new FileRepository<>("data/users.ser");
        this.departmentRepository = new FileRepository<>("data/departments.ser");
        //initialize services
        this.authService = new AuthService(userRepository);
        this.departmentService = new DepartmentService(departmentRepository);
        this.doctorService = new DoctorService(userRepository, this.departmentService);
        //defaults
        authService.seedDefaultAdmin();
        departmentService.seedDefaultDepartments();
    }

    public AuthService getAuthService(){
        return this.authService;
    }

    public DepartmentService getDepartmentService(){
        return this.departmentService;
    }

    public DoctorService getDoctorService(){
        return this.doctorService;
    }
}
