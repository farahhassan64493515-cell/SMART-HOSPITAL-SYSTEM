package model;

public class Doctor extends User{
    private static final long serialVersionUID = 1L; //java serialization requirement

    public Doctor(String id,String name, String username, String password){
        super(id,name,username,password,Role.DOCTOR);
    }
}
