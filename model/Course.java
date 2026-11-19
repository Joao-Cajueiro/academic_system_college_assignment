package model;

import dto.CourseReport;

public abstract class Course implements Reportable<CourseReport> {
    private String name;
    private String code;
    private int studyLoad;

    public Course(String name, String code, int studyLoad) {
        this.name = name;
        this.code = code;
        this.studyLoad = studyLoad;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public int getStudyLoad() {
        return studyLoad;
    }

    public void setStudyLoad(int studyLoad) {
        this.studyLoad = studyLoad;
    }

    public void printCourseDetails() {
        System.out.println(
                this.getName() + " - " + this.getCode() + "\nCarga horária: " + this.getStudyLoad() + "h");
    }

    @Override
    public CourseReport generateReport() {
        return new CourseReport(this);
    }
}
