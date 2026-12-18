package app;

import model.Department;
import model.User;
import repository.FileRepository;
import repository.Repository;
import service.AuthService;
import service.DepartmentService;
import service.DoctorService;
import service.IAuthService;
import service.IDepartmentService;
import service.IDoctorService;
import service.ProxyAuthService;
import service.ProxyDepartmentService;
import service.ProxyDoctorService;

public class AppContext {
    //repository fields
    private final Repository<User, String> userRepository;
    private final Repository<Department, String> departmentRepository;
    //service fields
    private final IAuthService authService;
    private final IDepartmentService departmentService;
    private final IDoctorService doctorService;

    public AppContext(){
        //initialize repositories
        this.userRepository = new FileRepository<>("data/users.ser");
        this.departmentRepository = new FileRepository<>("data/departments.ser");
        //initialize services
        this.authService = new ProxyAuthService(new AuthService(userRepository));
        this.departmentService = new ProxyDepartmentService(new DepartmentService(departmentRepository));
        this.doctorService = new ProxyDoctorService(new DoctorService(userRepository, departmentService));
        //defaults
        authService.seedDefaultAdmin();
        departmentService.seedDefaultDepartments();
    }

    public IAuthService getAuthService(){
        return this.authService;
    }

    public IDepartmentService getDepartmentService(){
        return this.departmentService;
    }

    public IDoctorService getDoctorService(){
        return this.doctorService;
    }
}