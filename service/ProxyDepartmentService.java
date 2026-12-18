package service;

import exception.UnauthorizedAccessException;
import java.util.List;
import model.Department;
import model.Role;
import utility.SessionManager;

public class ProxyDepartmentService implements IDepartmentService {
    private final IDepartmentService delegate;

    public ProxyDepartmentService(IDepartmentService delegate) {
        if (delegate == null) {
            throw new IllegalArgumentException("DepartmentService delegate cannot be null.");
        }
        this.delegate = delegate;
    }

    /**
     * @throws UnauthorizedAccessException if the current user is not an ADMIN
     */
    @Override
    public Department createDepartment(String name, String description) {
        SessionManager.requireRole(Role.ADMIN);
        return delegate.createDepartment(name, description);
    }

    /**
     * @throws UnauthorizedAccessException if the current user is not an ADMIN
     */
    @Override
    public Department updateDepartment(String id, String name, String description) {
        SessionManager.requireRole(Role.ADMIN);
        return delegate.updateDepartment(id, name, description);
    }

    /**
     * @throws UnauthorizedAccessException if the current user is not an ADMIN
     */
    @Override
    public Department setDepartmentActiveStatus(String id, boolean active) {
        SessionManager.requireRole(Role.ADMIN);
        return delegate.setDepartmentActiveStatus(id, active);
    }

    @Override
    public Department getDepartmentById(String id) {
        return delegate.getDepartmentById(id);
    }

    @Override
    public List<Department> getAllDepartments() {
        return delegate.getAllDepartments();
    }

    @Override
    public List<Department> getActiveDepartments() {
        return delegate.getActiveDepartments();
    }

    @Override
    public void seedDefaultDepartments() {
        // Called during app startup before login
        delegate.seedDefaultDepartments();
    }
}