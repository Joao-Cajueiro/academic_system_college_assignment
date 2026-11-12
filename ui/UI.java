package ui;

import java.util.List;
import java.util.Scanner;

import dto.*;
import service.*;
import model.*;

public class UI {
    private final Scanner scanner = new Scanner(System.in);
    private final ReportService reportService;
    private final ClassGroupService classGroupService;
    private final LoginService loginService;

    public UI(ReportService reportService, ClassGroupService classGroupService, LoginService loginService) {
        this.reportService = reportService;
        this.classGroupService = classGroupService;
        this.loginService = loginService;
    }

    public void run() {
        boolean uiRunning = true;
        while (uiRunning) {
            showHomeMenu();
            int option = getIntegerInput();
            switch (option) {
                case 1 -> loginMenu();
                case 2 -> uiRunning = false;
                default -> System.out.println("Invalid option. Try again.\n");
            }
        }
    }

    private void loginMenu() {
        String identification = getIdentification();
        String password = getPassword();
        ServiceResult<User> loginResult = loginService.login(identification, password);
        if (!loginResult.getSuccess()) {
            System.out.println(loginResult.getMessage());
        } else {
            User user = loginResult.getData();
            showMenuFor(user);
        }
    }

    private void showHomeMenu() {
        System.out.println("Welcome to EduConnect!\n - - - - - - - - - - - - - - - - \n");
        System.out.println("1. Login");
        System.out.println("2. Exit");
    }

    private String getIdentification() {
        System.out.println("Enter Identification (Enrollment or Registration):\n");
        return this.scanner.nextLine();
    }

    private String getPassword() {
        System.out.println("Enter password:\n");
        return this.scanner.nextLine();
    }

    private void showMenuFor(User user) {
        Role userRole = user.getRole();
        switch (userRole) {
            case Role.ADMIN:
                showAdminMenu((Admin) user);
                break;
            case Role.STUDENT:
                showStudentMenu((Student) user);
                break;
            case Role.TEACHER:
                showTeacherMenu((Teacher) user);
                break;
            default:
                break;
        }
    }

    private void showStudentMenu(Student student) {
        boolean loggedIn = true;

        while (loggedIn) {
            System.out.println("EduConnect\n - - - - - - - - - - - - - - - - \n");
            System.out.println("1. Meus Dados");
            System.out.println("2. Meu Curso");
            System.out.println("3. Sair\n");
            int option = getIntegerInput();

            switch (option) {
                case 1 -> showStudentProfile(student);
                case 2 -> showStudentCourse(student);
                case 3 -> loggedIn = false;
                default -> System.out.println("Invalid option. Try again.");
            }
        }
    }

    private void showStudentProfile(Student student) {
        ServiceResult<StudentReport> studentReportResult = this.reportService.generateStudentReport(
                student.getEnrollment());
        if (!studentReportResult.getSuccess()) {
            System.out.println(studentReportResult.getMessage() + "\n");

        } else {
            StudentReport report = studentReportResult.getData();
            System.out.println(("Name: %s\n" +
                    "Enrollment: %s\n" +
                    "Course: %s (%s)\n").formatted(
                            report.getName(), report.getEnrollment(),
                            report.getCourseName(), report.getCourseCode())

            );
            System.out.println("Press Enter to back to main menu.");
            getStringInput();
        }

    }

    private void showStudentCourse(Student student) {
        ServiceResult<String> studentClassCodeResult = classGroupService.getClassGroupCodeForStudent(student,
                student.getEnrollment());
        if (!studentClassCodeResult.getSuccess()) {
            System.out.println(studentClassCodeResult.getMessage() + "\n");

        } else {
            String studentClassCode = studentClassCodeResult.getData();
            ServiceResult<ClassGroupReport> classGroupReportResult = reportService
                    .getClassGroupReport(studentClassCode);
            if (!classGroupReportResult.getSuccess()) {
                System.out.println(classGroupReportResult.getMessage() + "\n");
            } else {
                ClassGroupReport studentClassReport = classGroupReportResult.getData();
                System.out.println("Class Group Code: " + studentClassReport.getCode());
                System.out.println("Course: " + studentClassReport.getCourse().getName()
                        + " (" + studentClassReport.getCourse().getCode() + ")");
                System.out.println("Study Load: %dh".formatted(studentClassReport.getCourse().getStudyLoad()));
                System.out.println("Teacher: " + studentClassReport.getTeacher().getName());

                boolean viewingClass = true;
                while (viewingClass) {
                    System.out.println("1. See evaluations");
                    System.out.println("2. Go back\n");
                    int option = getIntegerInput();

                    switch (option) {
                        case 1 -> showStudentEvaluations(student, studentClassCode);
                        case 2 -> viewingClass = false;
                        default -> System.out.println("Invalid option. Try again.\n");
                    }
                }
            }
        }
    }

    private void showStudentEvaluations(Student student, String classGroupCode) {
        ServiceResult<List<EvaluationReport>> result = this.reportService.generateStudentEvaluationReport(
                classGroupCode, student.getEnrollment());
        if (!result.getSuccess()) {
            System.out.println(result.getMessage() + "\n");
        } else if (result.getData().isEmpty()) {
            System.out.println("No evaluations found for this class group.\n");
        } else {
            System.out.println("Evaluations for " + student.getName() + ":");
            for (int i = 0; i < result.getData().size(); i++) {
                EvaluationReport evaluation = result.getData().get(i);
                System.out.println("%d. Grade: %.2f".formatted(
                        i + 1,
                        evaluation.getGrade()));
            }
            System.out.println();
        }

        System.out.println("Press Enter to return to the class options.");
        getStringInput();
    }

    private void showAdminMenu(Admin admin) {

    }

    private void showTeacherMenu(Teacher teacher) {

    }

    private int getIntegerInput() {
        while (true) {
            try {
                return Integer.parseInt(this.scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private String getStringInput() {
        return this.scanner.nextLine();
    }
}
