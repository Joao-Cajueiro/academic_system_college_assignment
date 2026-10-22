package model;

import java.util.ArrayList;

public class ClassGroup {
    private String code;
    private Teacher teacher;
    private Course course;
    private ArrayList<Student> studentList;
    private ArrayList<Evaluation> studentEvaluations;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Teacher getTeacher() {
        return teacher;
    }

    public void setTeacher(Teacher teacher) {
        this.teacher = teacher;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public ArrayList<Student> getStudentList() {
        return studentList;
    }

    public void setStudentList(ArrayList<Student> studentList) {
        this.studentList = studentList;
    }

    public ArrayList<Evaluation> getStudentEvaluations() {
        return this.studentEvaluations;
    }

    public ClassGroup(String code, Teacher teacher, Course course) {
        this.code = code;
        this.teacher = teacher;
        this.course = course;
        this.studentList = new ArrayList<>();
        this.studentEvaluations = new ArrayList<>();
    }

    public void addStudent(Student student) {
        this.studentList.add(student);
    }

    public void removeStudent(Student student) {
        this.studentList.remove(student);
    }

    public void addEvaluation(Evaluation evaluation) {
        this.studentEvaluations.add(evaluation);
    }

    public void removeEvaluation(Evaluation evaluation) {
        this.studentEvaluations.remove(evaluation);
    }

    public Summary getSummary() {
        int totalStudents = this.studentList.size();
        Summary summary = new Summary(this.code, this.teacher, this.course, totalStudents);
        return summary;
    }

    public void printSummary() {
        Summary summary = getSummary();
        System.out.println(
                "Summary for class " + summary.classCode + "\nTeacher: " + summary.groupTeacher.getName()
                        + "\nCourse: " + summary.groupCourse.getName() + "\nTotal Students: " + summary.totalStudents);
    }

    private class Summary {
        private final String classCode;
        private final Teacher groupTeacher;
        private final Course groupCourse;
        private final int totalStudents;

        private Summary(String code, Teacher teacher, Course course, int totalStudents) {
            this.classCode = code;
            this.groupTeacher = teacher;
            this.groupCourse = course;
            this.totalStudents = totalStudents;
        }
    }
}
