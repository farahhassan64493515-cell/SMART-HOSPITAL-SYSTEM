package service;

import exception.UnauthorizedAccessException;
import exception.ValidationException;
import java.util.List;
import model.Role;
import model.User;
import utility.SessionManager;

public class ProxyAuthService implements IAuthService {
    private final IAuthService delegate;

    public ProxyAuthService(IAuthService delegate) {
        if (delegate == null) {
            throw new IllegalArgumentException("AuthService delegate cannot be null.");
        }
        this.delegate = delegate;
    }

    @Override
    public User login(String username, String password, Role selectedRole) {
        return delegate.login(username, password, selectedRole);
    }

    @Override
    public void logout() {
        delegate.logout();
    }

    /**
     * @throws UnauthorizedAccessException if the current user is not an ADMIN
     */
    @Override
    public User registerNewUser(String name, String username, String password, Role role) {
        //only ADMIN has the authority to register new users
        SessionManager.requireRole(Role.ADMIN); //returns an exception if current user is not ADMIN
        return delegate.registerNewUser(name, username, password, role);
    }

    @Override
    public void seedDefaultAdmin() {
        // Called during app startup before login
        delegate.seedDefaultAdmin();
    }

    /**
     * @throws ValidationException if no user is currently logged in
     * @throws UnauthorizedAccessException if the current user does not have access to change the password
     */
    @Override
    public void changePassword(String userId, String newPassword) {
        if (!SessionManager.isLoggedIn()) {
            throw new ValidationException("No user currently logged in.");
        }

        if (!(SessionManager.getCurrentUser().getId().equals(userId)
                || SessionManager.hasRole(Role.ADMIN))) { // not an admin and not the user whose password will be changed
            throw new UnauthorizedAccessException("Current user does not have access to change the password.");
        }

        delegate.changePassword(userId, newPassword);
    }

    /**
     * @throws UnauthorizedAccessException if the current user is not an ADMIN
     */
    @Override
    public void setUserActiveStatus(String id, boolean active) {
        //only ADMIN has the authority to change user active status
        SessionManager.requireRole(Role.ADMIN); //returns an exception if current user is not ADMIN
        delegate.setUserActiveStatus(id, active);
    }

    /**
     * @throws UnauthorizedAccessException if the current user is not an ADMIN
     */
    @Override
    public List<User> getAllUsers() {
        //only an Admin can list all system accounts.
        SessionManager.requireRole(Role.ADMIN); //returns an exception if current user is not ADMIN
        return delegate.getAllUsers();
    }

    @Override
    public List<User> getActiveUsersByRole(Role role) {
        return delegate.getActiveUsersByRole(role);
    }
}