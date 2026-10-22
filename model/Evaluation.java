package model;

public class Evaluation {
    private Student student;
    private double grade;

    public Evaluation(Student student, double grade) {
        this.student = student;
        if (!setGrade(grade)) {
            throw new IllegalArgumentException("A nota deve estar entre 0 e 10.");
        }
    }

    public Student getStudent() {
        return this.student;
    }

    public double getGrade() {
        return this.grade;
    }

    public boolean setGrade(double grade) {
        if (grade < 0 || grade > 10) {
            return false;
        }
        this.grade = grade;
        return true;
    }
}
