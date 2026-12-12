package factory;

import model.User;

public abstract class UserFactory {
    public abstract User createUser(String id, String name, String username,String password);

    public abstract String getIdPrefix();
}
