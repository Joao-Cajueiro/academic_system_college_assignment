package dto;

import model.Student;

public class StudentReport {
    private final String name;
    private final String enrollment;
    private final String courseName;
    private final String courseCode;

    public StudentReport(Student student) {
        this.name = student.getName();
        this.enrollment = student.getEnrollment();
        if (student.getCourse() == null) {
            this.courseName = null;
            this.courseCode = null;
        } else {
            this.courseName = student.getCourse().getName();
            this.courseCode = student.getCourse().getCode();
        }
    }

    public String getName() {
        return name;
    }

    public String getEnrollment() {
        return enrollment;
    }

    public String getCourseName() {
        return courseName;
    }

    public String getCourseCode() {
        return courseCode;
    }
}
