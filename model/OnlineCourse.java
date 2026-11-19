package model;

public class OnlineCourse extends Course {
    private String platform;

    public OnlineCourse(String name, String code, int studyLoad, String platform) {
        super(name, code, studyLoad);
        this.platform = platform;
    }

    @Override
    public void printCourseDetails() {
        super.printCourseDetails();
        System.out.println("Plataforma: " + this.platform);
    }
}
