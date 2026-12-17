package model;

public class Receptionist extends User {
    private static final long serialVersionUID = 1L; //java serialization requirement

    public Receptionist(String id,String name, String username, String password){
        super(id,name,username,password,Role.RECEPTIONIST);
    }
}
