package service;

import exception.EntityNotFoundException;
import exception.UnauthorizedAccessException;
import exception.ValidationException;
import factory.AccountantFactory;
import factory.AdminFactory;
import factory.DoctorFactory;
import factory.PharmacistFactory;
import factory.ReceptionistFactory;
import factory.UserFactory;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import model.Role;
import model.User;
import repository.Repository;
import utility.IdGenerator;
import utility.PasswordHasher;
import utility.SessionManager;
import utility.Validator;

public class AuthService { //user authentication or authorization
    private final Repository<User, String> userRepository;
    private final Map<Role, UserFactory> factories;

    /**
    @throws IllegalArgumentException if null user repository
    */
    public AuthService(Repository<User, String> userRepository){
        if(userRepository==null){
            throw new IllegalArgumentException("User repository cannot be null.");
        }
        this.userRepository=userRepository;

        this.factories = new EnumMap<>(Role.class); //enum map is a type built specifically for enum keys, to be faster than hashmaps 
        this.factories.put(Role.ADMIN, new AdminFactory());
        this.factories.put(Role.DOCTOR, new DoctorFactory());
        this.factories.put(Role.PHARMACIST, new PharmacistFactory());
        this.factories.put(Role.RECEPTIONIST, new ReceptionistFactory());
        this.factories.put(Role.ACCOUNTANT, new AccountantFactory());
    }

    /**
    @throws ValidationException if null or empty username, password, or role
    @throws ValidationException if account trying to login to is decativated
    @throws UnauthorizedAccessException if invalid username, password, or role
    */
    public User login(String username,String password, Role selectedRole){
        if(Validator.isEmpty(username)){
            throw new ValidationException("Username cannot be null or empty");
        }
        if(Validator.isEmpty(password)){
            throw new ValidationException("Password cannot be null or empty");
        }
        if(!Validator.isValidRole(selectedRole)){
            throw new ValidationException("Role cannot be null");
        }

        List<User> allUsers = userRepository.findAll();
        for (User u: allUsers) {
            if ( u.getRole() == selectedRole
                 && u.getUsername().equals(username)
                 && PasswordHasher.verify(password, u.getPassword())) {
                if (!u.getActiveStatus()) {
                    throw new ValidationException("Account is deactivated. Contact an administrator.");
                }
                SessionManager.login(u);
                return u;
            }
        }
        throw new UnauthorizedAccessException("Invalid username, password, or role.");
    }

    public void logout(){
        SessionManager.logout();
    }

    /**
    @throws ValidationException if null or empty or invalid name, username, password, or role
    @throws ValidationException if the entered username is a duplicate
    @throws UnauthorizedAccessException if the current user is not an ADMIN
    */
    public User registerNewUser(String name,String username, String password, Role role){
        //only ADMIN has the authority to register new users
        SessionManager.requireRole(Role.ADMIN); //returns an exception if current user is not ADMIN
        //validate inputs
        if(Validator.isEmpty(name)){
            throw new ValidationException("Name cannot be null or empty");
        }
        if(!Validator.isValidUsername(username)){
            throw new ValidationException("Username cannot be null or empty, or contain whitespace characters.");
        }
        if(!Validator.isValidPassword(password)){
            throw new ValidationException("Password cannot be null or empty, or contain whitespace characters; and it must be at least 8 characters long.");
        }
        if(!Validator.isValidRole(role)){
            throw new ValidationException("Role cannot be null");
        }

        List<User> allUsers=userRepository.findAll();
        for(User u: allUsers){
            if(username.equals(u.getUsername())){
                throw new ValidationException("There cannot be 2 users with the same username.");
            }
        }

        String hashed=PasswordHasher.hash(password); //hash the password
        UserFactory factory = factories.get(role); //get required factory for the user's role
        String prefix=factory.getIdPrefix();  //get prefix for the id of this user role
        String id=IdGenerator.generateNextIDFromEntities(prefix,allUsers);  //generate unique id
        
        User u= factory.createUser(id,name,username,hashed);
        userRepository.save(u);
        return u;
    }

    public void seedDefaultAdmin(){
        List<User> allUsers = userRepository.findAll();
        int adminCount=0;
        int adminNameCount=0;
        for(User u:allUsers){
            if(u.getRole()==Role.ADMIN){
                adminCount++;
                break;
            }
            if(u.getUsername().equals("admin")){
                adminNameCount++;
            }
        }
        if(adminCount==0){
            String username="admin";
            int counter=0;
            while(true){
                boolean flag=false;
                if(adminNameCount!=0){
                    for(User u:allUsers){
                        if(u.getUsername().equals(username)){
                            flag=true;
                            username= "admin"+counter;
                        }
                    }
                }
                counter++;
                if(!flag) break;
            }
            UserFactory factory = factories.get(Role.ADMIN);
            String prefix=factory.getIdPrefix();
            String id=IdGenerator.generateNextIDFromEntities(prefix,allUsers);
            User a = factory.createUser(id,"Admin",username,PasswordHasher.hash("admin123"));
            userRepository.save(a);
        }
    }

    /**
    @throws ValidationException if no user is currently logged in
    @throws ValidationException if entered ID or password is null or blank
    @throws ValidationException if entered password is less than 8 characters
    @throws EntityNotFoundException if no user exists with the entered ID
    @throws UnauthorizedAccessException if the current user does not have access to change the password
    */
    public void changePassword(String userId,String newPassword){
        if(Validator.isEmpty(userId)||Validator.isEmpty(newPassword)){
            throw new ValidationException("Entered ID and Password cannot be null or empty.");
        }

        if(!SessionManager.isLoggedIn()){
            throw new ValidationException("No user currently logged in.");
        }

        if(!(SessionManager.getCurrentUser().getId().equals(userId) 
            || SessionManager.hasRole(Role.ADMIN))){ // not an admin and not the user whose password will be changed
                throw new UnauthorizedAccessException("Current user does not have access to change the password.");
        }

        User u=userRepository.findById(userId);
        if(u==null){
            throw new EntityNotFoundException("No user exists with this entered ID.");
        }

        if(!Validator.isValidPassword(newPassword)){
            throw new ValidationException("New password is invalid.");
        }

        String hashed=PasswordHasher.hash(newPassword);
        u.setPassword(hashed);
        userRepository.save(u);
    }

    /**
    @throws UnauthorizedAccessException if the current user is not an ADMIN
    @throws ValidationException if entered ID is null or blank
    @throws ValidationException if logged-in admin is trying to deactivate his own account
    @throws EntityNotFoundException if no user exists with the entered ID
    */
    public void setUserActiveStatus(String id, boolean active){
        //only ADMIN has the authority to register new users
        SessionManager.requireRole(Role.ADMIN); //returns an exception if current user is not ADMIN
        if(Validator.isEmpty(id)){
            throw new ValidationException("Entered ID cannot be null or empty.");
        }

        //avoid the logged-in admin from deactivating his own account
        if(!active && SessionManager.getCurrentUser().getId().equals(id)){
            throw new ValidationException("Admin cannot deactivate their own active session and lock themselves out.");
        }

        User u=userRepository.findById(id);
        if(u==null){
            throw new EntityNotFoundException("No user exists with this entered ID.");
        }

        u.setActiveStatus(active);
        userRepository.save(u);
    }

    /**
    @throws UnauthorizedAccessException if the current user is not an ADMIN
    */
    public List<User> getAllUsers(){
        //only an Admin can list all system accounts.
        SessionManager.requireRole(Role.ADMIN); //returns an exception if current user is not ADMIN
        return userRepository.findAll();
    }

    /**
    @throws ValidationException if entered role is null
    */
    public List<User> getActiveUsersByRole(Role role){
        if(!Validator.isValidRole(role)){
            throw new ValidationException("Role cannot be null.");
        }

        List<User> allUsers=userRepository.findAll();
        List<User> filtered=new ArrayList<>();
        for(User u: allUsers){
            if(u.getRole()==role && u.getActiveStatus()){
                filtered.add(u);
            }
        }

        return filtered;
    }
}
