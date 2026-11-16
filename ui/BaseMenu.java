package ui;

import java.util.Optional;
import java.util.Scanner;
import service.ReportService;
import service.ClassGroupService;
import service.EvaluationService;

public abstract class BaseMenu {
    private final Scanner scanner = new Scanner(System.in);
    protected final ReportService reportService;
    protected final ClassGroupService classGroupService;
    protected final EvaluationService evaluationService;

    protected BaseMenu(ReportService reportService, ClassGroupService classGroupService,
            Optional<EvaluationService> evaluationService) {
        this.reportService = reportService;
        this.classGroupService = classGroupService;
        this.evaluationService = evaluationService.orElse(null);
    }

    protected int getIntegerInput() {
        while (true) {
            try {
                return Integer.parseInt(this.scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("| Please enter a valid number.");
            }
        }
    }

    protected String getStringInput() {
        return this.scanner.nextLine();
    }

    protected void printHeader() {
        System.out.println(
                "\n - - - - - - - - - - - - - - - - \n" +
                        "EduConnect" +
                        "\n - - - - - - - - - - - - - - - - \\n");
    }

    protected void printOption(String optionText) {
        System.out.println("-> " + optionText);
    }

    protected void printInfo(String infoText) {
        System.out.println("|  " + infoText);
    }

    protected void printError(String errorMessage) {
        System.out.println("?  " + errorMessage);
    }
}
