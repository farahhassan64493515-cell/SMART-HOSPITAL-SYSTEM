package service;

import exception.EntityNotFoundException;
import exception.UnauthorizedAccessException;
import exception.ValidationException;

import java.util.ArrayList;
import java.util.List;
import model.Department;
import model.Role;
import repository.Repository;
import utility.IdGenerator;
import utility.SessionManager;
import utility.Validator;

public class DepartmentService {
    private final Repository<Department, String> departmentRepository;

    public DepartmentService(Repository<Department, String> repo){
        if(repo==null){
            throw new IllegalArgumentException("Department Repository cannot be null.");
        }
        this.departmentRepository=repo;
    }

    /**
    @throws ValidationException if null or empty name, or null description
    @throws UnauthorizedAccessException if the current user is not an ADMIN
    */
    public Department createDepartment(String name, String description){
        //only ADMIN has the authority to create new Departments
        SessionManager.requireRole(Role.ADMIN); //returns an exception if current user is not ADMIN
        //validate inputs
        if(Validator.isEmpty(name)){
            throw new ValidationException("Name cannot be null or empty");
        }
        if(description==null){ //can be empty but not null
            throw new ValidationException("Description cannot be null.");
        }

        List<Department> allDepts=departmentRepository.findAll();
        for(Department d: allDepts){ //ensure no other department has that same name to avoid duplicates 
            if (d.getName().trim().equalsIgnoreCase(name.trim())) {
                throw new ValidationException("There cannot be 2 departments with the same name.");
            } 
        }
        String id = IdGenerator.generateNextIDFromEntities("DEPT", allDepts);

        Department d = new Department(id, name.trim(), description);
        departmentRepository.save(d);
        return d;
    }

    /**
    @throws ValidationException if null or empty name or id, or null description
    @throws ValidationException if entered name is a duplicate
    @throws UnauthorizedAccessException if the current user is not an ADMIN
    @throws EntityNotFoundException if no department exists with the entered ID
    */
    public Department updateDepartment(String id, String name, String description){
        //only ADMIN has the authority to update existing Departments
        SessionManager.requireRole(Role.ADMIN); //returns an exception if current user is not ADMIN
        //validate inputs
        if(Validator.isEmpty(id)){
            throw new ValidationException("Department ID cannot be null or empty");
        }
        if(Validator.isEmpty(name)){
            throw new ValidationException("Department name cannot be null or empty");
        }
        if(description==null){ //can be empty but not null
            throw new ValidationException("Department description cannot be null.");
        }

        Department dep = departmentRepository.findById(id);
        if(dep==null){
            throw new EntityNotFoundException("No department exists with this entered ID.");
        }

        List<Department> allDepts=departmentRepository.findAll();
        for(Department d: allDepts){ //ensure no other department has that same name to avoid duplicates 
            if (!d.getId().equals(id) && d.getName().trim().equalsIgnoreCase(name.trim())) {
                throw new ValidationException("There cannot be 2 departments with the same name.");
            } 
        }

        dep.setName(name.trim());
        dep.setDescription(description);
        departmentRepository.save(dep);
        return dep;
    }

    /**
    @throws ValidationException if null or empty id
    @throws UnauthorizedAccessException if the current user is not an ADMIN
    @throws EntityNotFoundException if no department exists with the entered ID
    */
    public Department setDepartmentActiveStatus(String id, boolean active){
        //only ADMIN has the authority to update existing Departments active status
        SessionManager.requireRole(Role.ADMIN); //returns an exception if current user is not ADMIN
        //validate inputs
        if(Validator.isEmpty(id)){
            throw new ValidationException("Department ID cannot be null or empty");
        }

        Department dep = departmentRepository.findById(id);
        if(dep==null){
            throw new EntityNotFoundException("No department exists with this entered ID.");
        }

        dep.setActiveStatus(active);
        departmentRepository.save(dep);
        return dep;
    }
    
    /**
    @throws ValidationException if null or empty id
    @throws EntityNotFoundException if no department exists with the entered ID
    */
    public Department getDepartmentById(String id){
        //validate inputs
        if(Validator.isEmpty(id)){
            throw new ValidationException("Department ID cannot be null or empty");
        }

        Department dep = departmentRepository.findById(id);
        if(dep==null){
            throw new EntityNotFoundException("No department exists with this entered ID.");
        }
        return dep;
    }

    public List<Department> getAllDepartments(){
        return new ArrayList<Department>(departmentRepository.findAll());
    }

    public List<Department> getActiveDepartments(){
        List<Department> allDepts=departmentRepository.findAll();
        List<Department> activeDepts=new ArrayList<Department>();
        for (Department d: allDepts){
            if(d.getActiveStatus()){
                activeDepts.add(d);
            }
        }
        return activeDepts;
    }

    public void seedDefaultDepartments() {
        if (!departmentRepository.findAll().isEmpty()) {
            return;
        }

        String[][] defaults = {
            {"Cardiology", "Heart and cardiovascular system care"},
            {"Pediatrics", "Medical care for infants, children, and adolescents"},
            {"Dermatology", "Diagnosis and treatment of skin, hair, and nail conditions"},
            {"Neurology", "Disorders of the brain, spinal cord, and nervous system"},
            {"Orthopedics", "Musculoskeletal system, bones, joints, and ligaments"},
            {"General Medicine", "Primary care, internal medicine, and routine checkups"},
            {"Dentistry", "Oral health, preventive dental care, and dental procedures"}
        };

        for (String[] entry : defaults) {
            List<Department> current = departmentRepository.findAll();
            String id = IdGenerator.generateNextIDFromEntities("DEPT", current);
            departmentRepository.save(new Department(id, entry[0], entry[1]));
        }
    }

}
