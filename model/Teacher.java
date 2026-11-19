package model;

import dto.TeacherReport;

public class Teacher extends User implements Authenticable, Reportable<TeacherReport> {
    private String name;
    private Course specialty;
    private String registration;

    public Teacher(String name, Course specialty, String registration,
            String username, String password) {
        Role role = Role.TEACHER;
        super(username, role, password);
        if (specialty == null) {
            throw new IllegalArgumentException("O curso de especialidade do professor é obrigatório.");
        }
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

    public Course getSpecialty() {
        return specialty;
    }

    public void setSpecialty(Course specialty) {
        if (specialty == null) {
            throw new IllegalArgumentException("O curso de especialidade do professor é obrigatório.");
        }
        this.specialty = specialty;
    }

    public String getRegistration() {
        return registration;
    }

    @Override
    public boolean authenticate(String inputPassword) {
        return java.util.Objects.equals(inputPassword, this.getPassword());
    }

    @Override
    public TeacherReport generateReport() {
        return new TeacherReport(this);
    }
}
