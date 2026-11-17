package dto;

import java.util.List;
import model.ClassGroup;
import model.Course;
import model.Teacher;

public class ClassGroupReport {
    private final String code;
    private final Teacher teacher;
    private final Course course;
    private final Integer studentAmount;
    private final List<Integer> pendingExamCodes;
    private final List<Integer> completedExamCodes;

    public ClassGroupReport(ClassGroup classGroup, List<ExamSummaryReport> examReports) {
        this.code = classGroup.getCode();
        this.teacher = classGroup.getTeacher();
        this.course = classGroup.getCourse();
        this.studentAmount = classGroup.getStudentList().size();
        this.pendingExamCodes = examReports.stream()
                .filter(report -> !report.isCompleted())
                .map(ExamSummaryReport::getExamCode)
                .toList();
        this.completedExamCodes = examReports.stream()
                .filter(ExamSummaryReport::isCompleted)
                .map(ExamSummaryReport::getExamCode)
                .toList();
    }

    public String getCode() {
        return this.code;
    }

    public Teacher getTeacher() {
        return this.teacher;
    }

    public Course getCourse() {
        return this.course;
    }

    public Integer getStudentAmount() {
        return this.studentAmount;
    }

    public List<Integer> getPendingExamCodes() {
        return this.pendingExamCodes;
    }

    public List<Integer> getCompletedExamCodes() {
        return this.completedExamCodes;
    }
}
