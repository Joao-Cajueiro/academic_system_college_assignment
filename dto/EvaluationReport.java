package dto;

import model.Evaluation;

public class EvaluationReport {
    private final String studentName;
    private final String classGroupCode;
    private final Double grade;

    public EvaluationReport(String classGroupCode, Evaluation evaluation) {
        this.studentName = evaluation.getStudent().getName();
        this.classGroupCode = classGroupCode;
        this.grade = evaluation.getGrade();
    }

    public String getStudentName() {
        return studentName;
    }

    public String getClassGroupCode() {
        return classGroupCode;
    }

    public Double getGrade() {
        return grade;
    }

}
