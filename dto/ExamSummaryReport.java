package dto;

import java.time.LocalDate;
import model.Exam;

public class ExamSummaryReport {
    private final int examCode;
    private final LocalDate date;
    private final String subject;
    private final int assignedStudentAmount;
    private final int pendingStudentAmount;

    public ExamSummaryReport(int examCode, Exam exam) {
        this.examCode = examCode;
        this.date = exam.getDate();
        this.subject = exam.getSubject();
        this.assignedStudentAmount = exam.getEvaluations().size();
        this.pendingStudentAmount = (int) exam.getEvaluations().stream()
                .filter(evaluation -> evaluation.isPending())
                .count();
    }

    public int getExamCode() {
        return this.examCode;
    }

    public LocalDate getDate() {
        return this.date;
    }

    public String getSubject() {
        return this.subject;
    }

    public int getAssignedStudentAmount() {
        return this.assignedStudentAmount;
    }

    public int getPendingStudentAmount() {
        return this.pendingStudentAmount;
    }

    public boolean isCompleted() {
        return this.pendingStudentAmount == 0;
    }
}
