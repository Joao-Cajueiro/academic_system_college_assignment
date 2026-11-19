package ui;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import dto.ClassGroupReport;
import dto.EvaluationReport;
import dto.ExamSummaryReport;
import dto.StudentReport;
import dto.TeacherReport;
import model.ClassGroup;
import model.Evaluation;
import model.Exam;
import model.Teacher;
import service.ClassGroupService;
import service.EvaluationService;
import service.ReportService;
import service.ServiceResult;

public class TeacherMenu extends BaseMenu {
    private final Teacher teacher;
    private final EvaluationService evaluationService;

    protected TeacherMenu(
            Teacher user,
            Scanner scanner,
            ReportService reportService,
            ClassGroupService classGroupService,
            EvaluationService evaluationService) {
        super(scanner, reportService, classGroupService);
        this.teacher = user;
        this.evaluationService = evaluationService;
    }

    protected void run() {
        boolean loggedIn = true;

        while (loggedIn) {
            printHeader("Menu Principal");
            printOption("1. Meus Dados");
            printOption("2. Minhas Turmas");
            printOption("3. Criar Prova");
            printOption("4. Atribuir Notas");
            printOption("5. Sair");
            int option = getIntegerInput();

            switch (option) {
                case 1 -> showTeacherProfile();
                case 2 -> promptForClassGroup(false);
                case 3 -> promptForClassGroup(true);
                case 4 -> promptForPendingExamClassGroup();
                case 5 -> loggedIn = false;
                default -> printError("Invalid option. Try again.");
            }
        }
    }

    protected void showTeacherProfile() {
        TeacherReport report = teacher.generateReport();
        printHeader("Teacher Profile");
        printInfo("Name: " + report.getName());
        printInfo("Registration: " + report.getRegistration());
        printInfo("Specialty: " + report.getSpecialty()
                + " (" + report.getSpecialtyCode() + ")");
        System.out.println();

        waitForEnter("Press Enter to return to the main menu.");
    }

    protected void showTeacherClassGroups(List<ClassGroupReport> classGroupReports) {
        printHeader("Class Groups for teacher");
        for (int i = 0; i < classGroupReports.size(); i++) {
            ClassGroupReport report = classGroupReports.get(i);
            printOption("%d. %s - %s".formatted(
                    i + 1,
                    report.getCourse().getName(),
                    report.getCode()));
        }
        System.out.println();
    }

    protected void promptForClassGroup(boolean creatingExam) {
        boolean selectingClassGroup = true;
        while (selectingClassGroup) {
            ServiceResult<List<ClassGroupReport>> result = getTeacherClassGroupReports();
            if (!result.getSuccess()) {
                printError(result.getMessage());
                return;
            }

            List<ClassGroupReport> classGroupReports = result.getData();

            if (classGroupReports.isEmpty()) {
                printInfo("No class groups found.");
                waitForEnter("Press Enter to return to the main menu.");
                return;
            }

            showTeacherClassGroups(classGroupReports);
            String prompt = creatingExam
                    ? "Select the class for the exam or enter 0 to return to the main menu:"
                    : "Select a class to view details or enter 0 to return to the main menu:";
            int option = promptForMenuSelection(prompt, classGroupReports.size());
            if (option == 0) {
                return;
            }

            ClassGroupReport selectedClassGroup = classGroupReports.get(option - 1);
            if (creatingExam) {
                if (selectedClassGroup.getStudentAmount() == 0) {
                    printError("Cannot create an exam for a class with no students.");
                    waitForEnter("Press Enter to return to the main menu.");
                    return;
                }
                showCreateExamMenu(selectedClassGroup.getCode());
                return;
            } else {
                showClassGroupDetails(selectedClassGroup);
            }
        }
    }

    protected void promptForPendingExamClassGroup() {
        ServiceResult<List<ClassGroupReport>> result = getTeacherClassGroupReports();
        if (!result.getSuccess()) {
            printError(result.getMessage());
            return;
        }

        List<ClassGroupReport> classGroupsWithPendingExams = result.getData().stream()
                .filter(classGroup -> !classGroup.getPendingExamCodes().isEmpty())
                .toList();
        if (classGroupsWithPendingExams.isEmpty()) {
            printInfo("No classes have pending exams.");
            waitForEnter("Press Enter to return to the main menu.");
            return;
        }

        showTeacherClassGroups(classGroupsWithPendingExams);
        int option = promptForMenuSelection(
                "Select a class to assign grades or enter 0 to return to the main menu:",
                classGroupsWithPendingExams.size());
        if (option > 0) {
            showPendingExams(classGroupsWithPendingExams.get(option - 1));
        }
    }

    private ServiceResult<List<ClassGroupReport>> getTeacherClassGroupReports() {
        ServiceResult<List<ClassGroup>> classGroupsResult = classGroupService.getClassGroupsForTeacher(
                teacher, teacher.getRegistration());
        if (!classGroupsResult.getSuccess()) {
            return new ServiceResult<>(false, classGroupsResult.getMessage(), null);
        }

        List<ClassGroupReport> reports = new ArrayList<>();
        for (ClassGroup classGroup : classGroupsResult.getData()) {
            ServiceResult<ClassGroupReport> reportResult = reportService.getClassGroupReport(classGroup.getCode());
            if (!reportResult.getSuccess()) {
                return new ServiceResult<>(false, reportResult.getMessage(), null);
            }
            reports.add(reportResult.getData());
        }
        return new ServiceResult<>(true, "Teacher class group reports generated successfully", reports);
    }

    protected void showClassGroupDetails(ClassGroupReport classGroupReport) {
        boolean viewingDetails = true;
        while (viewingDetails) {
            ServiceResult<ClassGroupReport> reportResult = reportService.getClassGroupReport(
                    classGroupReport.getCode());
            if (!reportResult.getSuccess()) {
                printError(reportResult.getMessage());
                return;
            }
            classGroupReport = reportResult.getData();

            printHeader("Class Group Details");
            printInfo("%s (%s)".formatted(
                    classGroupReport.getCourse().getName(),
                    classGroupReport.getCourse().getCode()));
            printInfo("Teacher: " + (classGroupReport.getTeacher() == null
                    ? "Not assigned"
                    : classGroupReport.getTeacher().getName()));
            printInfo("Pending exams: " + classGroupReport.getPendingExamCodes().size());
            printInfo("Completed exams: " + classGroupReport.getCompletedExamCodes().size());
            printInfo("Students enrolled: " + classGroupReport.getStudentAmount());
            System.out.println();
            printOption("1. See pending exams");
            printOption("2. See completed exams");
            printOption("3. See students");
            printOption("0. Return to class groups");

            int option = promptForMenuSelection("Choose an option:", 3);
            switch (option) {
                case 1 -> showPendingExams(classGroupReport);
                case 2 -> showCompletedExams(classGroupReport);
                case 3 -> showClassGroupStudents(classGroupReport.getCode());
                case 0 -> viewingDetails = false;
                default -> throw new IllegalStateException("Unexpected menu selection");
            }
        }
    }

    protected void showPendingExams(ClassGroupReport classGroupReport) {
        showExams(classGroupReport, true);
    }

    protected void showCompletedExams(ClassGroupReport classGroupReport) {
        showExams(classGroupReport, false);
    }

    private void showExams(ClassGroupReport classGroupReport, boolean pending) {
        ServiceResult<List<ExamSummaryReport>> result = reportService.generateExamReportsForClassGroup(
                classGroupReport.getCode());
        if (!result.getSuccess()) {
            printError(result.getMessage());
            return;
        }

        List<ExamSummaryReport> exams = result.getData().stream()
                .filter(report -> pending
                        ? classGroupReport.getPendingExamCodes().contains(report.getExamCode())
                        : classGroupReport.getCompletedExamCodes().contains(report.getExamCode()))
                .toList();
        String header = pending ? "Pending Exams" : "Completed Exams";
        if (exams.isEmpty()) {
            printHeader(header);
            printInfo("No %s exams.".formatted(pending ? "pending" : "completed"));
            waitForEnter("Press Enter to return to Class Group Details.");
            return;
        }

        printHeader(header);
        for (int i = 0; i < exams.size(); i++) {
            ExamSummaryReport report = exams.get(i);
            String summary = "%d. Exam code: %d | Date: %s | Subject: %s | Students: %d".formatted(
                    i + 1,
                    report.getExamCode(),
                    report.getDate(),
                    report.getSubject(),
                    report.getAssignedStudentAmount());
            if (pending) {
                summary += " | Pending: %d".formatted(report.getPendingStudentAmount());
            }
            printOption(summary);
        }
        int option = promptForMenuSelection(
                pending
                        ? "Select an exam to continue grading or enter 0 to go back:"
                        : "Select an exam to see details or enter 0 to go back:",
                exams.size());
        if (option > 0) {
            ExamSummaryReport selectedExam = exams.get(option - 1);
            if (pending) {
                showGradingMenu(classGroupReport.getCode(), selectedExam.getExamCode());
            } else {
                showCompletedExamDetails(classGroupReport.getCode(), selectedExam);
            }
        }
    }

    protected void showCompletedExamDetails(String classGroupCode, ExamSummaryReport examReport) {
        ServiceResult<List<EvaluationReport>> result = reportService.generateEvaluationReportsForExam(
                classGroupCode, examReport.getExamCode());
        if (!result.getSuccess()) {
            printError(result.getMessage());
            return;
        }

        printHeader("Completed Exam Details");
        printInfo("Date: " + examReport.getDate());
        printInfo("Subject: " + examReport.getSubject());
        for (EvaluationReport evaluation : result.getData()) {
            printInfo("%s | Attendance: %s | Grade: %s".formatted(
                    evaluation.getStudentName(),
                    Boolean.TRUE.equals(evaluation.getAttendance()) ? "Present" : "Absent",
                    evaluation.getGrade() == null ? "N/A" : "%.2f".formatted(evaluation.getGrade())));
        }
        waitForEnter("Press Enter to return to Class Group Details.");
    }

    private int promptForMenuSelection(String prompt, int itemCount) {
        while (true) {
            printOption(prompt);
            int option = getIntegerInput();
            if (option >= 0 && option <= itemCount) {
                return option;
            }
            printError("Enter a number from 0 to %d.".formatted(itemCount));
        }
    }

    protected void showClassGroupStudents(String classGroupCode) {
        ServiceResult<List<StudentReport>> result = reportService.generateStudentReportsForClassGroup(classGroupCode);
        if (!result.getSuccess()) {
            printError(result.getMessage());
            return;
        }

        List<StudentReport> reports = result.getData();
        if (reports.isEmpty()) {
            printHeader("Class group - %s".formatted(classGroupCode));
            printInfo("No students are enrolled in this class.");
            waitForEnter("Press Enter to return to Class Group Details.");
            return;
        }

        boolean viewingStudents = true;
        while (viewingStudents) {
            printHeader("Class group - %s".formatted(classGroupCode));
            for (int i = 0; i < reports.size(); i++) {
                StudentReport student = reports.get(i);
                printOption("%d. %s (%s)".formatted(i + 1, student.getName(), student.getEnrollment()));
            }
            int option = promptForMenuSelection(
                    "Select a student to view evaluations or enter 0 to go back:",
                    reports.size());
            if (option == 0) {
                viewingStudents = false;
            } else {
                viewStudentEvaluations(reports.get(option - 1).getEnrollment());
            }
        }
    }

    protected void viewStudentEvaluations(String studentEnrollment) {
        printHeader("Student Evaluations");
        ServiceResult<String> classGroupCodeResult = classGroupService.getClassGroupCodeForStudent(
                teacher, studentEnrollment);
        if (!classGroupCodeResult.getSuccess()) {
            printError(classGroupCodeResult.getMessage());
        } else {
            ServiceResult<List<EvaluationReport>> result = reportService.generateStudentEvaluationReport(
                    classGroupCodeResult.getData(), studentEnrollment);
            if (!result.getSuccess()) {
                printError(result.getMessage());
            } else {
                List<EvaluationReport> evaluations = result.getData();
                String studentName = evaluations.isEmpty()
                        ? studentEnrollment
                        : evaluations.getFirst().getStudentName();
                printInfo("Evaluations for: " + studentName);
                for (int i = 0; i < evaluations.size(); i++) {
                    EvaluationReport evaluation = evaluations.get(i);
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
                if (evaluations.isEmpty()) {
                    printInfo("No evaluations found for this student.");
                }
            }
            waitForEnter("Press Enter to return to the student list.");
        }
    }

    protected void showCreateExamMenu(String classGroupCode) {
        printHeader("Create new exam");
        printOption("Enter the exam's date (YYYY-mm-yy)");
        LocalDate examDate = getDateInput();
        printOption("Enter the exam's subject");
        String examSubject = getStringInput();

        ServiceResult<Integer> result = classGroupService.createExam(teacher, classGroupCode, examDate, examSubject);

        if (!result.getSuccess()) {
            printError(result.getMessage());
        } else {
            printInfo(result.getMessage());
            printInfo("Exam code: " + result.getData());
            printInfo("");
            waitForEnter("Press Enter to return to the main menu.");
        }
    }

    protected void showGradingMenu(String classGroupCode, int examCode) {
        boolean grading = true;
        while (grading) {
            ServiceResult<Exam> examResult = classGroupService.getExamByCode(
                    teacher, classGroupCode, examCode);
            if (!examResult.getSuccess()) {
                printError(examResult.getMessage());
                return;
            }

            Exam exam = examResult.getData();
            List<Evaluation> pendingEvaluations = exam.getEvaluations().stream()
                    .filter(Evaluation::isPending)
                    .toList();
            printHeader("Grading - Exam %d".formatted(examCode));
            printInfo("Date: " + exam.getDate());
            printInfo("Subject: " + exam.getSubject());
            if (pendingEvaluations.isEmpty()) {
                printInfo("This exam has no pending evaluations.");
                waitForEnter("Press Enter to return to Class Group Details.");
                return;
            }

            for (int i = 0; i < pendingEvaluations.size(); i++) {
                Evaluation evaluation = pendingEvaluations.get(i);
                String status = evaluation.getAttendance() == null
                        ? "Attendance not recorded"
                        : "Present, grade pending";
                printOption("%d. %s (%s)".formatted(
                        i + 1,
                        evaluation.getStudent().getName(),
                        status));
            }
            int selectedEvaluation = promptForMenuSelection(
                    "Select a student to grade or enter 0 to return:",
                    pendingEvaluations.size());
            if (selectedEvaluation == 0) {
                return;
            }

            int attendanceOption = promptForMenuSelection(
                    "1. Present  2. Absent  (0 to cancel)",
                    2);
            if (attendanceOption == 0) {
                continue;
            }

            boolean attendance = attendanceOption == 1;
            Double grade = attendance ? promptForGrade() : null;
            Evaluation evaluation = pendingEvaluations.get(selectedEvaluation - 1);
            ServiceResult<Evaluation> assignmentResult = evaluationService.assignEvaluationResult(
                    teacher,
                    classGroupCode,
                    examCode,
                    evaluation,
                    attendance,
                    grade);
            if (!assignmentResult.getSuccess()) {
                printError(assignmentResult.getMessage());
            } else {
                printInfo(assignmentResult.getMessage());
            }
        }
    }

    private Double promptForGrade() {
        while (true) {
            printOption("Enter a grade from 0 to 10:");
            String input = getStringInput();
            try {
                double grade = Double.parseDouble(input);
                if (Double.isFinite(grade) && grade >= 0 && grade <= 10) {
                    return grade;
                }
            } catch (NumberFormatException ignored) {
                // Prompt again for an invalid numeric grade.
            }
            printError("Grade must be a number from 0 to 10.");
        }
    }

    private void waitForEnter(String prompt) {
        printOption(prompt);
        getStringInput();
    }

}
