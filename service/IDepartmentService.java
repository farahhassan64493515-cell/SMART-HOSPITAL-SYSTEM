package service;

import java.util.List;
import model.Department;

public interface IDepartmentService {
    Department createDepartment(String name, String description);
    Department updateDepartment(String id, String name, String description);
    Department setDepartmentActiveStatus(String id, boolean active);
    Department getDepartmentById(String id);
    List<Department> getAllDepartments();
    List<Department> getActiveDepartments();
    void seedDefaultDepartments();
}