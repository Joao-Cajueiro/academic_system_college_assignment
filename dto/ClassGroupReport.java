package dto;

import model.ClassGroup;
import model.Course;
import model.Teacher;

public class ClassGroupReport {
    private final String code;
    private final Teacher teacher;
    private final Course course;
    private final Integer studentAmount;

    public ClassGroupReport(ClassGroup classGroup) {
        this.code = classGroup.getCode();
        this.teacher = classGroup.getTeacher();
        this.course = classGroup.getCourse();
        this.studentAmount = classGroup.getStudentList().size();
    }

    public String getCode() {
        return this.code;
    }

    public Teacher getTeacher() {
        return this.teacher;
    }

    public Course getCourse() {
        return this.course;
    }

    public Integer getStudentAmount() {
        return this.studentAmount;
    }
}
