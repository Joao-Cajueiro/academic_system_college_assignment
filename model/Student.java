package model;

public class Student {
    private String name;
    private int enrollment;
    private Course course;

    public Student(String name, int enrollment, Course course) {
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
}
