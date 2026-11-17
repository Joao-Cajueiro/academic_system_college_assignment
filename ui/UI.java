package ui;

import java.util.Optional;
import java.util.Scanner;
import service.*;
import model.*;

public class UI extends BaseMenu {
    private final Scanner scanner = new Scanner(System.in);
    private final LoginService loginService;
    private final EvaluationService evaluationService;

    public UI(
            ReportService reportService,
            ClassGroupService classGroupService,
            LoginService loginService,
            EvaluationService evaluationService) {
        super(reportService, classGroupService, Optional.empty());
        this.loginService = loginService;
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
                    printError("Invalid option. Try again.\n");
            }
        }
    }

    private void login() {
        String identification = getIdentification();
        String password = getPassword();
        ServiceResult<User> loginResult = loginService.login(identification, password);
        if (!loginResult.getSuccess()) {
            printError(loginResult.getMessage());
        } else {
            User user = loginResult.getData();
            runMenuFor(user);
        }
    }

    private void showHomeMenu() {
        printHeader("Home");
        printOption("1. Login");
        printOption("2. Exit");
    }

    private void runMenuFor(User user) {
        Role userRole = user.getRole();
        switch (userRole) {
            case Role.ADMIN:
                AdminMenu adminMenu = new AdminMenu((Admin) user, reportService, classGroupService);
                adminMenu.run();
                break;
            case Role.STUDENT:
                StudentMenu studentMenu = new StudentMenu((Student) user, reportService, classGroupService);
                studentMenu.run();
                break;
            case Role.TEACHER:
                TeacherMenu teacherMenu = new TeacherMenu(
                        (Teacher) user, reportService, classGroupService, evaluationService);
                teacherMenu.run();
                break;
            default:
                break;
        }
    }

    private String getIdentification() {
        printOption("Enter Identification (Enrollment or Registration):\n");
        return this.scanner.nextLine();
    }

    private String getPassword() {
        printOption("Enter password:\n");
        return this.scanner.nextLine();
    }
}
