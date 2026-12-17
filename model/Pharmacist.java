package model;

public class Pharmacist extends User {
    private static final long serialVersionUID = 1L; //java serialization requirement

    public Pharmacist(String id,String name, String username, String password){
        super(id,name,username,password,Role.PHARMACIST);
    }
}
