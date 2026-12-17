package service;
import model.User;
import repository.Repository;

public class DoctorService {
    private final Repository<User, String> userRepository;
    private final DepartmentService departmentService;

    public DoctorService(Repository<User, String> userRepository, DepartmentService departmentService){
        if(userRepository==null){
            throw new IllegalArgumentException("User Repository cannit be null.");
        }
        if(departmentService==null){
            throw new IllegalArgumentException("Department Service cannot be null");
        }
        this.userRepository=userRepository;
        this.departmentService=departmentService;
    }
}
