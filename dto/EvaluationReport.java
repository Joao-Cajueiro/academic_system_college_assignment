package dto;

import java.time.LocalDate;
import model.Exam;
import model.Evaluation;

public class EvaluationReport {
    private final String studentName;
    private final String classGroupCode;
    private final Double grade;
    private final Boolean attendance;
    private final LocalDate date;
    private final String subject;

    public EvaluationReport(String classGroupCode, Exam exam, Evaluation evaluation) {
        this.studentName = evaluation.getStudent().getName();
        this.classGroupCode = classGroupCode;
        this.grade = evaluation.getGrade();
        this.attendance = evaluation.getAttendance();
        this.date = exam.getDate();
        this.subject = exam.getSubject();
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

    public Boolean getAttendance() {
        return attendance;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getSubject() {
        return subject;
    }

}
