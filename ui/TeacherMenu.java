package ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import dto.ClassGroupReport;
import dto.StudentReport;
import dto.TeacherReport;
import model.ClassGroup;
import model.Evaluation;
import model.Teacher;
import service.ClassGroupService;
import service.ReportService;
import service.ServiceResult;

public class TeacherMenu extends BaseMenu {
    private final Teacher teacher;

    protected TeacherMenu(Teacher user, ReportService reportService, ClassGroupService classGroupService) {
        super(reportService, classGroupService, Optional.empty());
        this.teacher = user;
    }

    protected void run() {
        boolean loggedIn = true;

        while (loggedIn) {
            printHeader("Menu Principal");
            printOption("1. Meus Dados");
            printOption("2. Minhas Turmas");
            printOption("3. Sair");
            int option = getIntegerInput();

            switch (option) {
                case 1 -> showTeacherProfile();
                case 2 -> showTeacherClassGroups();
                case 3 -> loggedIn = false;
                default -> printError("Invalid option. Try again.");
            }
        }
    }

    protected void showTeacherProfile() {
        TeacherReport report = teacher.generateReport();
        printHeader("Teacher Profile");
        printInfo("Name: " + report.getName());
        printInfo("Registration: " + report.getRegistration());
        printInfo("Specialty: " + report.getSpecialty());
        System.out.println();

        printOption("Press Enter to return to the main menu.");
        getStringInput();
    }

    protected void showTeacherClassGroups() {
        ServiceResult<List<ClassGroup>> result = classGroupService.getClassGroupsForTeacher(teacher,
                teacher.getRegistration());
        if (!result.getSuccess()) {
            printError(result.getMessage());
        } else {
            printHeader("Class Groups for teacher");
            List<ClassGroup> classGroups = result.getData();
            List<ClassGroupReport> classGroupReports = new ArrayList<>();

            for (ClassGroup classGroup : classGroups) {
                classGroupReports.add(new ClassGroupReport(classGroup));
            }

            for (int i = 0; i < classGroupReports.size(); i++) {
                ClassGroupReport report = classGroupReports.get(i);
                System.out.println("\n - - - - - - - - - - - - - - - - -");
                printOption("%d:".formatted(i + 1));
                printInfo(report.getCourse().getName() + " (%s)".formatted(report.getCourse().getCode()));
                printInfo(report.getCode());
                printInfo(report.getStudentAmount() + " students enrolled");
            }
            System.out.println();
            printOption("Select class number to view students or enter 0 to return to the main menu:");
            int option = getIntegerInput();

            boolean viewingClass = true;
            while (viewingClass) {
                if (option == 0) {
                    viewingClass = false;
                } else if (option < 1 || option > classGroupReports.size()) {
                    printError("Invalid class number. Try again.");
                    printOption("Select class number to view students or enter 0 to return to the main menu:");
                    option = getIntegerInput();
                } else {
                    option--;
                    showClassGroupStudents(classGroupReports.get(option).getCode());
                    viewingClass = false;
                }
            }
        }
    }

    protected void showClassGroupStudents(String classGroupCode) {
        ServiceResult<List<StudentReport>> result = reportService.generateStudentReportsForClassGroup(classGroupCode);
        if (!result.getSuccess()) {
            printError(result.getMessage());
        } else {
            List<StudentReport> reports = result.getData();
            printHeader("Class group - %s".formatted(classGroupCode));
            for (int i = 0; i < reports.size(); i++) {
                StudentReport student = reports.get(i);
                printOption("%d. %s (%s)".formatted(i + 1, student.getName(), student.getEnrollment()));
            }
            System.out.println();
            printOption("Select student number to view student evaluations or enter 0 to return to classgroup view.");
            int option = getIntegerInput();
            boolean viewingStudent = true;
            while (viewingStudent) {
                if (option == 0) {
                    viewingStudent = false;
                } else {
                    option--;
                    viewStudentEvaluations(reports.get(option).getEnrollment());
                }
            }
            showTeacherClassGroups();
        }
    }

    protected void viewStudentEvaluations(String studentEnrollment) {
        printHeader("Student Evaluations");
        ServiceResult<List<Evaluation>> result = classGroupService.getEvaluationsForStudent(teacher, studentEnrollment);
        if (!result.getSuccess()) {
            printError(result.getMessage());
        } else {
            List<Evaluation> studentEvaluations = result.getData();
            String studentName = studentEvaluations.getFirst().getStudent().getName();

            printInfo("Evaluations for: " + studentName);
            for (int i = 0; i < studentEvaluations.size(); i++) {
                Evaluation currEval = studentEvaluations.get(i);
                printInfo("%d. Date: XX/XX/XXXX\n".formatted(i + 1));
                printInfo("  Subject: TO IMPLEMENT");
                printInfo("  Grade: %.2f".formatted(currEval.getGrade()));
                printInfo("");
            }
            printOption("Press Enter to return to Class Group view.");
            getStringInput();
        }
    }

    protected void addEvaluationForStudent(String classGroupCode, String studentEnrollment) {

    }
}
