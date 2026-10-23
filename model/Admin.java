package model;

public class Admin extends User implements CanAuthenticate {

    public Admin(String username, String role, String password) {
        super(username, role, password);
    }

    @Override
    public boolean authenticate(String inputPassword) {
        return inputPassword.equals(this.getPassword());
    }
}
