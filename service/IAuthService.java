package service;

import java.util.List;
import model.Role;
import model.User;

public interface IAuthService {
    User login(String username, String password, Role selectedRole);
    void logout();
    User registerNewUser(String name, String username, String password, Role role);
    void seedDefaultAdmin();
    void changePassword(String userId, String newPassword);
    void setUserActiveStatus(String id, boolean active);
    List<User> getAllUsers();
    List<User> getActiveUsersByRole(Role role);
}