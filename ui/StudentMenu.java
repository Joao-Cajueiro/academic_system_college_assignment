package ui;

import java.util.List;
import java.util.Scanner;
import dto.ClassGroupReport;
import dto.EvaluationReport;
import dto.StudentReport;
import model.Student;
import service.ClassGroupService;
import service.ReportService;
import service.ServiceResult;

public class StudentMenu extends BaseMenu {
    private final Student student;

    protected StudentMenu(
            Student user,
            Scanner scanner,
            ReportService reportService,
            ClassGroupService classGroupService) {
        super(scanner, reportService, classGroupService);
        this.student = user;
    }

    protected void run() {
        boolean loggedIn = true;

        while (loggedIn) {
            printHeader("Menu Principal");
            printOption("1. Meus Dados");
            printOption("2. Meu Curso");
            printOption("3. Sair");
            int option = getIntegerInput();

            switch (option) {
                case 1 -> showStudentProfile();
                case 2 -> showStudentCourse();
                case 3 -> loggedIn = false;
                default -> printError("Invalid option. Try again.");
            }
        }
    }

    private void showStudentProfile() {
        StudentReport report = student.generateReport();
        printHeader("Student Profile");
        printInfo("Name: " + report.getName());
        printInfo("Enrollment: " + report.getEnrollment());
        printInfo("Course: %s (%s)".formatted(report.getCourseName(), report.getCourseCode()));
        System.out.println();
        printOption("Press Enter to return to the main menu.");
        getStringInput();
    }

    private void showStudentCourse() {
        printHeader("My Course");
        ServiceResult<String> studentClassCodeResult = classGroupService.getClassGroupCodeForStudent(student,
                student.getEnrollment());
        if (!studentClassCodeResult.getSuccess()) {
            printError(studentClassCodeResult.getMessage());
        } else {
            String studentClassCode = studentClassCodeResult.getData();
            ServiceResult<ClassGroupReport> classGroupReportResult = reportService
                    .getClassGroupReport(studentClassCode);
            if (!classGroupReportResult.getSuccess()) {
                printError(classGroupReportResult.getMessage());
            } else {
                ClassGroupReport studentClassReport = classGroupReportResult.getData();
                printInfo("Class Group Code: " + studentClassReport.getCode());
                printInfo("Course: " + studentClassReport.getCourse().getName()
                        + " (" + studentClassReport.getCourse().getCode() + ")");
                printInfo("Study Load: %dh".formatted(studentClassReport.getCourse().getStudyLoad()));
                printInfo("Teacher: " + studentClassReport.getTeacher().getName());
                System.out.println();

                boolean viewingClass = true;
                while (viewingClass) {
                    printOption("1. See evaluations");
                    printOption("2. Go back");
                    int option = getIntegerInput();

                    switch (option) {
                        case 1 -> showStudentEvaluations(studentClassCode);
                        case 2 -> viewingClass = false;
                        default -> printError("Invalid option. Try again.");
                    }
                }
            }
        }
    }

    private void showStudentEvaluations(String classGroupCode) {
        printHeader("My Evaluations");
        ServiceResult<List<EvaluationReport>> result = this.reportService.generateStudentEvaluationReport(
                classGroupCode, student.getEnrollment());
        if (!result.getSuccess()) {
            printError(result.getMessage());
        } else if (result.getData().isEmpty()) {
            printInfo("No evaluations found for this class group.");
        } else {
            printInfo("Evaluations for " + student.getName() + ":");
            for (int i = 0; i < result.getData().size(); i++) {
                EvaluationReport evaluation = result.getData().get(i);
                printInfo("%d. Date: %s".formatted(i + 1, evaluation.getDate()));
                printInfo("  Subject: %s".formatted(evaluation.getSubject()));
                printInfo("  Attendance: %s".formatted(
                        evaluation.getAttendance() == null
                                ? "Pending"
                                : evaluation.getAttendance() ? "Present" : "Absent"));
                printInfo("  Grade: %s".formatted(
                        evaluation.getGrade() == null ? "Pending" : "%.2f".formatted(evaluation.getGrade())));
                printInfo("");
            }
            System.out.println();
        }

        printOption("Press Enter to return to the class options.");
        getStringInput();
    }
}
