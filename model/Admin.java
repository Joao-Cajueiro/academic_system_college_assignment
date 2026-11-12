package model;

public class Admin extends User implements Authenticable {

    public Admin(String username, Role role, String password) {
        super(username, role, password);
    }

    @Override
    public boolean authenticate(String inputPassword) {
        return java.util.Objects.equals(inputPassword, this.getPassword());
    }
}
