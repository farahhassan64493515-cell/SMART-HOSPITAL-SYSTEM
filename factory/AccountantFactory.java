package factory;

import model.Accountant;
import model.User;

public class AccountantFactory extends UserFactory {
    @Override
    public User createUser(String id, String name, String username,String password){
        return new Accountant(id,name,username,password);
    }
    @Override
    public String getIdPrefix(){
        return "ACC";
    }
}
