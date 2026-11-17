package ui;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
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
                printError("Please enter a valid number.");
            }
        }
    }

    protected String getStringInput() {
        return this.scanner.nextLine();
    }

    protected LocalDate getDateInput() {
        while (true) {
            String input = this.scanner.nextLine();
            if (input.matches("\\d{4}-\\d{2}-\\d{2}")) {
                try {
                    return LocalDate.parse(input);
                } catch (DateTimeParseException e) {
                    // Invalid calendar date; prompt again.
                }
            }
            printError("Please enter a valid date in YYYY-MM-DD format.");
        }
    }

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
