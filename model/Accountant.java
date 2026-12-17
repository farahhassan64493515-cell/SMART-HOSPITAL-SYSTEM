package model;

public class Accountant extends User {
    private static final long serialVersionUID = 1L; //java serialization requirement

    public Accountant(String id,String name, String username, String password){
        super(id,name,username,password,Role.ACCOUNTANT);
    }
}
