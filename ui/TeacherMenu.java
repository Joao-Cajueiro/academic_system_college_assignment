package ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import dto.ClassGroupReport;
import dto.TeacherReport;
import model.ClassGroup;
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
            printHeader();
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
        ServiceResult<TeacherReport> reportResult = reportService.generateTeacherReport(teacher.getRegistration());
        if (!reportResult.getSuccess()) {
            printError(reportResult.getMessage());
        } else {
            TeacherReport report = reportResult.getData();
            printHeader();
            printInfo("Name: " + report.getName());
            printInfo("Registration: " + report.getRegistration());
            printInfo("Specialty: " + report.getSpecialty());
            System.out.println();

            printOption("Press Enter to return to the main menu.");
            getStringInput();
        }
    }

    protected void showTeacherClassGroups() {
        ServiceResult<List<ClassGroup>> result = classGroupService.getClassGroupsForTeacher(teacher,
                teacher.getRegistration());
        if (!result.getSuccess()) {
            printError(result.getMessage());
        } else {
            List<ClassGroup> classGroups = result.getData();
            List<ClassGroupReport> classGroupReports = new ArrayList<>();

            for (ClassGroup classGroup : classGroups) {
                ServiceResult<ClassGroupReport> reportResult = reportService.getClassGroupReport(classGroup.getCode());
                if (!reportResult.getSuccess()) {
                    printError(reportResult.getMessage());
                    return;
                }

                classGroupReports.add(reportResult.getData());
            }

            for (int i = 0; i < classGroupReports.size(); i++) {
                ClassGroupReport report = classGroupReports.get(i);
                System.out.println("\n - - - - - - - - - - - - - - - - \n");
                printOption("%d:".formatted(i + 1));
                printInfo(report.getCourse().getName() + " (%s)".formatted(report.getCourse().getCode()));
                printInfo(report.getCode());
                printInfo(report.getStudentAmount() + " students enrolled");
            }
            System.out.println();
            printOption("Select class number to view students or enter 0 to return to the main menu:");
            int option = getIntegerInput();

            if (option == 0) {
                return;
            } else {
                showClassGroupDetails(classGroupReports.get(option).getCode());
            }
        }
    }

    protected void showClassGroupDetails(String classGroupCode) {

    }

    protected void viewStudent(String studentEnrollment) {

    }

    protected void addEvaluationForStudent(String classGroupCode, String studentEnrollment) {

    }
}
