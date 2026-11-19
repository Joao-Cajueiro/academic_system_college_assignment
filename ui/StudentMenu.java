package ui;

import java.util.List;
import java.util.Scanner;
import dto.ClassGroupReport;
import dto.EvaluationReport;
import dto.StudentReport;
import model.Student;
import service.ClassGroupService;
import service.ReportService;
import service.ServiceResult;

public class StudentMenu extends BaseMenu {
    private final Student student;

    protected StudentMenu(
            Student user,
            Scanner scanner,
            ReportService reportService,
            ClassGroupService classGroupService) {
        super(scanner, reportService, classGroupService);
        this.student = user;
    }

    protected void run() {
        boolean loggedIn = true;

        while (loggedIn) {
            printHeader("Menu Principal");
            printOption("1. Meus Dados");
            printOption("2. Meu Curso");
            printOption("3. Sair");
            int option = getIntegerInput();

            switch (option) {
                case 1 -> showStudentProfile();
                case 2 -> showStudentCourse();
                case 3 -> loggedIn = false;
                default -> printError("Opção inválida. Tente novamente.");
            }
        }
    }

    private void showStudentProfile() {
        StudentReport report = student.generateReport();
        printHeader("Meus dados");
        printInfo("Nome: " + report.getName());
        printInfo("Matrícula: " + report.getEnrollment());
        printInfo("Curso: %s (%s)".formatted(report.getCourseName(), report.getCourseCode()));
        System.out.println();
        waitForEnter("Pressione Enter para voltar ao menu principal.");
    }

    private void showStudentCourse() {
        printHeader("Meu curso");
        ServiceResult<String> studentClassCodeResult = classGroupService.getClassGroupCodeForStudent(student,
                student.getEnrollment());
        if (!studentClassCodeResult.getSuccess()) {
            printError(studentClassCodeResult.getMessage());
        } else {
            String studentClassCode = studentClassCodeResult.getData();
            ServiceResult<ClassGroupReport> classGroupReportResult = reportService
                    .getClassGroupReport(studentClassCode);
            if (!classGroupReportResult.getSuccess()) {
                printError(classGroupReportResult.getMessage());
            } else {
                ClassGroupReport studentClassReport = classGroupReportResult.getData();
                printInfo("Código da turma: " + studentClassReport.getCode());
                printInfo("Curso: " + studentClassReport.getCourse().getName()
                        + " (" + studentClassReport.getCourse().getCode() + ")");
                printInfo("Carga horária: %dh".formatted(studentClassReport.getCourse().getStudyLoad()));
                printInfo("Professor: " + studentClassReport.getTeacher().getName());
                System.out.println();

                boolean viewingClass = true;
                while (viewingClass) {
                    printOption("1. Ver avaliações");
                    printOption("2. Voltar");
                    int option = getIntegerInput();

                    switch (option) {
                        case 1 -> showStudentEvaluations(studentClassCode);
                        case 2 -> viewingClass = false;
                        default -> printError("Opção inválida. Tente novamente.");
                    }
                }
            }
        }
    }

    private void showStudentEvaluations(String classGroupCode) {
        printHeader("Minhas avaliações");
        ServiceResult<List<EvaluationReport>> result = this.reportService.generateStudentEvaluationReport(
                classGroupCode, student.getEnrollment());
        if (!result.getSuccess()) {
            printError(result.getMessage());
        } else if (result.getData().isEmpty()) {
            printInfo("Nenhuma avaliação encontrada para esta turma.");
        } else {
            printInfo("Avaliações de " + student.getName() + ":");
            for (int i = 0; i < result.getData().size(); i++) {
                EvaluationReport evaluation = result.getData().get(i);
                printInfo("%d. Data: %s".formatted(i + 1, evaluation.getDate()));
                printInfo("  Disciplina: %s".formatted(evaluation.getSubject()));
                printInfo("  Presença: %s".formatted(
                        evaluation.getAttendance() == null
                                ? "Pendente"
                                : evaluation.getAttendance() ? "Presente" : "Ausente"));
                printInfo("  Nota: %s".formatted(
                        evaluation.getGrade() == null ? "Pendente" : "%.2f".formatted(evaluation.getGrade())));
                printInfo("");
            }
            System.out.println();
        }

        waitForEnter("Pressione Enter para voltar às opções da turma.");
    }
}
