package dto;

import model.Course;

public class CourseReport {
    private final String name;
    private final String code;
    private final int studyLoad;

    public CourseReport(Course course) {
        this.name = course.getName();
        this.code = course.getCode();
        this.studyLoad = course.getStudyLoad();
    }

    public String getName() {
        return name;
    }

    public String getCode() {
        return code;
    }

    public int getStudyLoad() {
        return studyLoad;
    }
}
