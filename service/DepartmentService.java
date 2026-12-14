package service;

import model.Department;
import repository.Repository;

public class DepartmentService {
    private final Repository<Department, String> departmentRepository;

    public DepartmentService(Repository<Department, String> repo){
        if(repo==null){
            throw new IllegalArgumentException("Department Repository cannot be null.");
        }
        this.departmentRepository=repo;
    }
}
