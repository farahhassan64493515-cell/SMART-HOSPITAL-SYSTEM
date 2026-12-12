package utility;

import exception.UnauthorizedAccessException;
import exception.ValidationException;
import java.util.Set;
import model.Role;
import model.User;

/*
SessionManager is a static-only utility class (utility package) that acts as the in-memory 
session tracker for the running application. 
It answers three questions anywhere in your codebase without passing a User object through every method call: 
Who is currently logged in? Are they logged in at all? Do they have permission to perform this action?
*/
public class SessionManager {
    private static User currentUser; //holds currently logged-in user, or null if no on is logged-in

    private SessionManager() {} //because it is a utility class with static methods

    //getter
    public static User getCurrentUser(){return currentUser;}

    /**
    @throws ValidationException current user is null or inactive
    */
    public static void login(User user){
        if(user!=null && user.getActiveStatus()){ //an inactive user cannot hold an active session
            currentUser=user;
        }
        else{
            throw new ValidationException("Currently logged-in user cannot be null or inactive.");
        }
    }

    public static void logout(){
        currentUser=null;
    }

    public static boolean isLoggedIn(){
        return currentUser!=null;
    }

    public static boolean hasRole(Role r){ //check if the role of the currently logged-in user matches the Role r
        if(!isLoggedIn()){
            return false;
        }
        else{
            return r==currentUser.getRole();
        }
    }

    /**
    @throws UnauthorizedAccessException if no active user has the required role
    @throws IllegalArgumentException if no roles are entered (null or empty)
    */
    public static void requireRole(Set<Role> roles){
        if(roles==null || roles.isEmpty()){
            throw new IllegalArgumentException("Allowed roles cannot be null or empty.");
        }
        if(!isLoggedIn() || !currentUser.getActiveStatus()){
            throw new UnauthorizedAccessException("No logged in user.");
        }
        if (!roles.contains(currentUser.getRole())){
            throw new UnauthorizedAccessException("User does not have the required role for this task.");
        }
    }
    public static void requireRole(Role... allowedRoles){ //variable number of arguments of type Role
        if(allowedRoles==null || allowedRoles.length==0){
            throw new IllegalArgumentException("Allowed roles cannot be null or empty.");
        }
        if(!isLoggedIn() || !currentUser.getActiveStatus()){
            throw new UnauthorizedAccessException("No logged in user.");
        }
        for(Role r: allowedRoles){
            if (r==currentUser.getRole()){
                return;
            }
        }
        throw new UnauthorizedAccessException("User does not have the required role for this task."); 
    }
}
