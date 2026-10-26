package model;

public class Student extends User implements Authenticable, Reportable {
    private String name;
    private int enrollment;
    private Course course;

    public Student(String name, int enrollment, Course course,
            String username, String role, String password) {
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

    public int getEnrollment() {
        return enrollment;
    }

    public void setEnrollment(int enrollment) {
        this.enrollment = enrollment;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    @Override
    public boolean authenticate(String inputPassword) {
        return inputPassword.equals(this.getPassword());
    }

    public void generateReport() {
        System.out.println("--- STUDENT REPORT ---");
        System.out.println(
                "Name: " + this.getName() +
                        "\nEnrollment: " + this.getEnrollment() +
                        "\nCourse: " + this.getCourse());
        System.out.println("----------------------");
    }
}
