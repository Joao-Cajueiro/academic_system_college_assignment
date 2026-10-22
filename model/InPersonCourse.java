package model;

public class InPersonCourse extends Course {
    private String classroom;

    public InPersonCourse(String name, String code, int studyLoad, String classroom) {
        super(name, code, studyLoad);
        this.classroom = classroom;
    }

    @Override
    public void printCourseDetails() {
        super.printCourseDetails();
        System.out.println("Classroom: " + this.classroom);
    }
}
