package model;

public class Course {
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
                this.getName() + " - " + this.getCode() + "\nStudy Load: " + this.getStudyLoad() + "h");
    }

    public void generateReport() {
        System.out.println("--- COURSE REPORT ---\n");
        this.printCourseDetails();
        System.out.println("---------------------");
    }
}
