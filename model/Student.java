package model;

import dto.StudentReport;

public class Student extends User implements Authenticable, Reportable<StudentReport> {
    private String name;
    private String enrollment;
    private Course course;

    public Student(String name, String enrollment, Course course,
            String username, String password) {
        Role role = Role.STUDENT;
        super(username, role, password);
        this.name = name;
        this.enrollment = enrollment;
        this.course = course;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEnrollment() {
        return enrollment;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    @Override
    public boolean authenticate(String inputPassword) {
        return java.util.Objects.equals(inputPassword, this.getPassword());
    }

    @Override
    public StudentReport generateReport() {
        return new StudentReport(this);
    }
}
