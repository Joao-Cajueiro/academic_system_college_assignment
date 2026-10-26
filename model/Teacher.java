package model;

public class Teacher extends User implements Authenticable, Reportable {
    private String name;
    private String specialty;
    private String registration;

    public Teacher(String name, String specialty, String registration,
            String username, String role, String password) {
        super(username, role, password);
        this.name = name;
        this.specialty = specialty;
        this.registration = registration;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

    public String getRegistration() {
        return registration;
    }

    public void setRegistration(String registration) {
        this.registration = registration;
    }

    @Override
    public boolean authenticate(String inputPassword) {
        return inputPassword.equals(this.getPassword());
    }

    public void generateReport() {
        System.out.println("--- TEACHER REPORT ---");
        System.out.println(
                "Name: " + this.getName() +
                        "\nSpecialty: " + this.getSpecialty() +
                        "\nRegistration: " + this.getRegistration());
        System.out.println("----------------------");
    }
}
