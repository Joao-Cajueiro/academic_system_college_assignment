package ui;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;
import service.ReportService;
import service.ClassGroupService;

public abstract class BaseMenu {
    protected final Scanner scanner;
    protected final ReportService reportService;
    protected final ClassGroupService classGroupService;

    protected BaseMenu(Scanner scanner, ReportService reportService, ClassGroupService classGroupService) {
        this.scanner = scanner;
        this.reportService = reportService;
        this.classGroupService = classGroupService;
    }

    protected int getIntegerInput() {
        while (true) {
            try {
                return Integer.parseInt(this.scanner.nextLine());
            } catch (NumberFormatException e) {
                printError("Digite um número válido.");
            }
        }
    }

    protected String getStringInput() {
        return this.scanner.nextLine();
    }

    protected void waitForEnter() {
        waitForEnter("Pressione Enter para continuar.");
    }

    protected void waitForEnter(String prompt) {
        printOption(prompt);
        getStringInput();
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
            printError("Digite uma data válida no formato AAAA-MM-DD.");
        }
    }

    protected void printHeader(String pageName) {
        System.out.println();
        System.out.println("- - - - - - - - - - - - - - - - -");
        System.out.println("|          EduConnect           |");
        System.out.println("- - - - - - - - - - - - - - - - -");
        System.out.println("| Página atual: %s".formatted(pageName));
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
