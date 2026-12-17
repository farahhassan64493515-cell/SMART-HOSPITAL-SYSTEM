package factory;

import model.Admin;
import model.User;

public class AdminFactory extends UserFactory {
    @Override
    public User createUser(String id, String name, String username,String password){
        return new Admin(id,name,username,password);
    }
    @Override
    public String getIdPrefix(){
        return "ADM";
    }
}
