package model;

import exception.ValidationException;
import java.io.Serializable;
import utility.Validator;

public abstract class User implements Identifiable<String>, Serializable {
    private static final long serialVersionUID = 1L; //needed with serializable

    private final String id;
    private Role role;
    private String name;

    private boolean active;

    private String username;
    private String hashedPassword; //hashed password

    //constructor
    protected User(String id, String name, String username, String hashedPassword, Role role){
        if (Validator.isEmpty(id)) {
            throw new ValidationException("ID cannot be null or blank.");
        }
        this.id = id.trim();
        setName(name);
        setUsername(username);
        setPassword(hashedPassword);
        setRole(role);
        this.active=true;
    }

    //setters
    public final void setName(String name){
        if(Validator.isEmpty(name)){
            throw new ValidationException("Name cannot be null or blank.");
        }
        this.name=name.trim();
    }

    public final void setUsername(String username){
        if(Validator.isEmpty(username)){
            throw new ValidationException("Username cannot be null or blank.");
        }
        this.username=username.trim();
    }

    public final void setPassword(String hashedPassword){
        if(Validator.isEmpty(hashedPassword)){
            throw new ValidationException("Password cannot be null or blank.");
        }
        this.hashedPassword=hashedPassword.trim();
    }

    private final void setRole(Role role){
        if(!Validator.isValidRole(role)){
            throw new ValidationException("Role cannot be null or blank.");
        }
        this.role=role;
    }

    public void setActive(){
        active=true;
    }
    public void setInactive(){
        active=false;
    }
    public void setActiveStatus(boolean active){
        this.active=active;
    }

    //getters
    public boolean getActiveStatus(){return active;}
    @Override
    public String getId(){return id;}
    public String getName(){return name;}
    public Role getRole(){return role;}
    public String getRoleStr(){return role.name();}
    public String getUsername(){return username;}
    public String getPassword(){return hashedPassword;}
}
