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

    // TODO: Add Current Page indicator below header
    protected void printHeader(String pageName) {
        System.out.println();
        System.out.println("- - - - - - - - - - - - - - - - -");
        System.out.println("|          EduConnect           |");
        System.out.println("- - - - - - - - - - - - - - - - -");
        System.out.println("| Current page: %s".formatted(pageName));
        System.out.println("- - - - - - - - - - - - - - - - -");

    }

    protected void printOption(String optionText) {
        System.out.println("|> " + optionText);
    }

    protected void printInfo(String infoText) {
        System.out.println("|  " + infoText);
    }

    protected void printError(String errorMessage) {
        System.out.println("|?  " + errorMessage);
    }
}
