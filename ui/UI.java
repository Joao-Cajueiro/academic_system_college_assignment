package ui;

import java.util.Scanner;
import service.*;
import model.*;

public class UI extends BaseMenu {
    private final LoginService loginService;
    private final StudentService studentService;
    private final TeacherService teacherService;
    private final CourseService courseService;
    private final EvaluationService evaluationService;

    public UI(
            ReportService reportService,
            ClassGroupService classGroupService,
            LoginService loginService,
            StudentService studentService,
            TeacherService teacherService,
            CourseService courseService,
            EvaluationService evaluationService) {
        super(new Scanner(System.in), reportService, classGroupService);
        this.loginService = loginService;
        this.studentService = studentService;
        this.teacherService = teacherService;
        this.courseService = courseService;
        this.evaluationService = evaluationService;
    }

    public void run() {
        boolean uiRunning = true;
        while (uiRunning) {
            showHomeMenu();
            int option = getIntegerInput();
            switch (option) {
                case 1:
                    login();
                    break;
                case 2:
                    uiRunning = false;
                    break;
                default:
                    printError("Opção inválida. Tente novamente.\n");
            }
        }
    }

    private void login() {
        String identification = getIdentification();
        String password = getPassword();
        ServiceResult<User> loginResult = loginService.login(identification, password);
        if (!loginResult.getSuccess()) {
            printError(loginResult.getMessage());
            waitForEnter("Pressione Enter para continuar.");
        } else {
            User user = loginResult.getData();
            runMenuFor(user);
        }
    }

    private void showHomeMenu() {
        printHeader("Início");
        printOption("1. Entrar");
        printOption("2. Sair");
    }

    private void runMenuFor(User user) {
        Role userRole = user.getRole();
        switch (userRole) {
            case Role.ADMIN:
                AdminMenu adminMenu = new AdminMenu(
                        (Admin) user,
                        scanner,
                        reportService,
                        classGroupService,
                        studentService,
                        teacherService,
                        courseService,
                        evaluationService);
                adminMenu.run();
                break;
            case Role.STUDENT:
                StudentMenu studentMenu = new StudentMenu(
                        (Student) user, scanner, reportService, classGroupService);
                studentMenu.run();
                break;
            case Role.TEACHER:
                TeacherMenu teacherMenu = new TeacherMenu(
                        (Teacher) user, scanner, reportService, classGroupService, evaluationService);
                teacherMenu.run();
                break;
            default:
                break;
        }
    }

    private String getIdentification() {
        printOption("Digite sua identificação (matrícula ou registro):\n");
        return this.scanner.nextLine();
    }

    private String getPassword() {
        printOption("Digite sua senha:\n");
        return this.scanner.nextLine();
    }
}
