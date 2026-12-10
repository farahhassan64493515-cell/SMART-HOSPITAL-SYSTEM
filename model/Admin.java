package model;

public class Admin extends User {
    private static final long serialVersionUID = 1L; //java serialization requirement

    public Admin(String id,String name, String username, String password){
        super(id,name,username,password,Role.ADMIN);
    }
}
