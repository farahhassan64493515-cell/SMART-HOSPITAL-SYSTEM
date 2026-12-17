package model;

import exception.ValidationException;
import java.io.Serializable;
import utility.Validator;

public class Department implements Identifiable<String>,Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private String name;
    private String description;
    private boolean active;

    public Department(String id,String name,String description){
        if(Validator.isEmpty(id)){
            throw new ValidationException("Department ID cannot be null or blank.");
        }
        this.id=id;
        this.active=true;
        setName(name);
        setDescription(description);
    }
    public Department(String id,String name){
        this(id,name,"");
    }


    //getters
    @Override
    public String getId(){return id;}
    public String getName(){return name;}
    public String getDescription(){return description;}
    public boolean getActiveStatus(){return active;}

    //setters
    public final void setName(String name){
        if(Validator.isEmpty(name)){
            throw new ValidationException("Department name cannot be null or blank.");
        }
        this.name=name;
    }
    public final void setDescription(String desc){
        if(desc==null){
            throw new ValidationException("Department description cannot be null.");
        }
        this.description=desc;
    }
    public void setActive(){
        active=true;
    }
    public void setInactive(){
        active =false;
    }
    public void setActiveStatus(boolean active){
        this.active=active;
    }

    @Override 
    public String toString() { return name; } //for dropdown menus in GUI
}
