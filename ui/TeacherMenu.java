package ui;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import dto.ClassGroupReport;
import dto.EvaluationReport;
import dto.ExamSummaryReport;
import dto.StudentReport;
import dto.TeacherReport;
import model.ClassGroup;
import model.Evaluation;
import model.Exam;
import model.Teacher;
import service.ClassGroupService;
import service.EvaluationService;
import service.ReportService;
import service.ServiceResult;

public class TeacherMenu extends BaseMenu {
    private final Teacher teacher;
    private final EvaluationService evaluationService;

    protected TeacherMenu(
            Teacher user,
            Scanner scanner,
            ReportService reportService,
            ClassGroupService classGroupService,
            EvaluationService evaluationService) {
        super(scanner, reportService, classGroupService);
        this.teacher = user;
        this.evaluationService = evaluationService;
    }

    protected void run() {
        boolean loggedIn = true;

        while (loggedIn) {
            printHeader("Menu Principal");
            printOption("1. Meus Dados");
            printOption("2. Minhas Turmas");
            printOption("3. Criar Prova");
            printOption("4. Atribuir Notas");
            printOption("5. Sair");
            int option = getIntegerInput();

            switch (option) {
                case 1 -> showTeacherProfile();
                case 2 -> promptForClassGroup(false);
                case 3 -> promptForClassGroup(true);
                case 4 -> promptForPendingExamClassGroup();
                case 5 -> loggedIn = false;
                default -> printError("Opção inválida. Tente novamente.");
            }
        }
    }

    protected void showTeacherProfile() {
        TeacherReport report = teacher.generateReport();
        printHeader("Meus dados");
        printInfo("Nome: " + report.getName());
        printInfo("Registro: " + report.getRegistration());
        printInfo("Especialidade: " + report.getSpecialty()
                + " (" + report.getSpecialtyCode() + ")");
        System.out.println();

        waitForEnter("Pressione Enter para voltar ao menu principal.");
    }

    protected void showTeacherClassGroups(List<ClassGroupReport> classGroupReports) {
        printHeader("Turmas do professor");
        for (int i = 0; i < classGroupReports.size(); i++) {
            ClassGroupReport report = classGroupReports.get(i);
            printOption("%d. %s - %s".formatted(
                    i + 1,
                    report.getCourse().getName(),
                    report.getCode()));
        }
        System.out.println();
    }

    protected void promptForClassGroup(boolean creatingExam) {
        boolean selectingClassGroup = true;
        while (selectingClassGroup) {
            ServiceResult<List<ClassGroupReport>> result = getTeacherClassGroupReports();
            if (!result.getSuccess()) {
                printError(result.getMessage());
                return;
            }

            List<ClassGroupReport> classGroupReports = result.getData();

            if (classGroupReports.isEmpty()) {
                printInfo("Nenhuma turma encontrada.");
                waitForEnter("Pressione Enter para voltar ao menu principal.");
                return;
            }

            showTeacherClassGroups(classGroupReports);
            String prompt = creatingExam
                    ? "Selecione a turma para a prova ou digite 0 para voltar ao menu principal:"
                    : "Selecione uma turma para ver os detalhes ou digite 0 para voltar ao menu principal:";
            int option = promptForMenuSelection(prompt, classGroupReports.size());
            if (option == 0) {
                return;
            }

            ClassGroupReport selectedClassGroup = classGroupReports.get(option - 1);
            if (creatingExam) {
                if (selectedClassGroup.getStudentAmount() == 0) {
                    printError("Não é possível criar uma prova para uma turma sem alunos.");
                    waitForEnter("Pressione Enter para voltar ao menu principal.");
                    return;
                }
                showCreateExamMenu(selectedClassGroup.getCode());
                return;
            } else {
                showClassGroupDetails(selectedClassGroup);
            }
        }
    }

    protected void promptForPendingExamClassGroup() {
        ServiceResult<List<ClassGroupReport>> result = getTeacherClassGroupReports();
        if (!result.getSuccess()) {
            printError(result.getMessage());
            return;
        }

        List<ClassGroupReport> classGroupsWithPendingExams = result.getData().stream()
                .filter(classGroup -> !classGroup.getPendingExamCodes().isEmpty())
                .toList();
        if (classGroupsWithPendingExams.isEmpty()) {
            printInfo("Nenhuma turma possui provas pendentes.");
            waitForEnter("Pressione Enter para voltar ao menu principal.");
            return;
        }

        showTeacherClassGroups(classGroupsWithPendingExams);
        int option = promptForMenuSelection(
                "Selecione uma turma para lançar notas ou digite 0 para voltar ao menu principal:",
                classGroupsWithPendingExams.size());
        if (option > 0) {
            showPendingExams(classGroupsWithPendingExams.get(option - 1));
        }
    }

    private ServiceResult<List<ClassGroupReport>> getTeacherClassGroupReports() {
        ServiceResult<List<ClassGroup>> classGroupsResult = classGroupService.getClassGroupsForTeacher(
                teacher, teacher.getRegistration());
        if (!classGroupsResult.getSuccess()) {
            return new ServiceResult<>(false, classGroupsResult.getMessage(), null);
        }

        List<ClassGroupReport> reports = new ArrayList<>();
        for (ClassGroup classGroup : classGroupsResult.getData()) {
            ServiceResult<ClassGroupReport> reportResult = reportService.getClassGroupReport(classGroup.getCode());
            if (!reportResult.getSuccess()) {
                return new ServiceResult<>(false, reportResult.getMessage(), null);
            }
            reports.add(reportResult.getData());
        }
        return new ServiceResult<>(true, "Relatórios das turmas do professor gerados com sucesso.", reports);
    }

    protected void showClassGroupDetails(ClassGroupReport classGroupReport) {
        boolean viewingDetails = true;
        while (viewingDetails) {
            ServiceResult<ClassGroupReport> reportResult = reportService.getClassGroupReport(
                    classGroupReport.getCode());
            if (!reportResult.getSuccess()) {
                printError(reportResult.getMessage());
                return;
            }
            classGroupReport = reportResult.getData();

            printHeader("Detalhes da turma");
            printInfo("%s (%s)".formatted(
                    classGroupReport.getCourse().getName(),
                    classGroupReport.getCourse().getCode()));
            printInfo("Professor: " + (classGroupReport.getTeacher() == null
                    ? "Não atribuído"
                    : classGroupReport.getTeacher().getName()));
            printInfo("Provas pendentes: " + classGroupReport.getPendingExamCodes().size());
            printInfo("Provas concluídas: " + classGroupReport.getCompletedExamCodes().size());
            printInfo("Alunos matriculados: " + classGroupReport.getStudentAmount());
            System.out.println();
            printOption("1. Ver provas pendentes");
            printOption("2. Ver provas concluídas");
            printOption("3. Ver alunos");
            printOption("0. Voltar às turmas");

            int option = promptForMenuSelection("Escolha uma opção:", 3);
            switch (option) {
                case 1 -> showPendingExams(classGroupReport);
                case 2 -> showCompletedExams(classGroupReport);
                case 3 -> showClassGroupStudents(classGroupReport.getCode());
                case 0 -> viewingDetails = false;
                default -> throw new IllegalStateException("Opção de menu inesperada.");
            }
        }
    }

    protected void showPendingExams(ClassGroupReport classGroupReport) {
        showExams(classGroupReport, true);
    }

    protected void showCompletedExams(ClassGroupReport classGroupReport) {
        showExams(classGroupReport, false);
    }

    private void showExams(ClassGroupReport classGroupReport, boolean pending) {
        ServiceResult<List<ExamSummaryReport>> result = reportService.generateExamReportsForClassGroup(
                classGroupReport.getCode());
        if (!result.getSuccess()) {
            printError(result.getMessage());
            return;
        }

        List<ExamSummaryReport> exams = result.getData().stream()
                .filter(report -> pending
                        ? classGroupReport.getPendingExamCodes().contains(report.getExamCode())
                        : classGroupReport.getCompletedExamCodes().contains(report.getExamCode()))
                .toList();
        String header = pending ? "Provas pendentes" : "Provas concluídas";
        if (exams.isEmpty()) {
            printHeader(header);
            printInfo("Nenhuma prova %s.".formatted(pending ? "pendente" : "concluída"));
            waitForEnter("Pressione Enter para voltar aos detalhes da turma.");
            return;
        }

        printHeader(header);
        for (int i = 0; i < exams.size(); i++) {
            ExamSummaryReport report = exams.get(i);
            String summary = "%d. Código da prova: %d | Data: %s | Disciplina: %s | Alunos: %d".formatted(
                    i + 1,
                    report.getExamCode(),
                    report.getDate(),
                    report.getSubject(),
                    report.getAssignedStudentAmount());
            if (pending) {
                summary += " | Pendentes: %d".formatted(report.getPendingStudentAmount());
            }
            printOption(summary);
        }
        int option = promptForMenuSelection(
                pending
                        ? "Selecione uma prova para continuar o lançamento de notas ou digite 0 para voltar:"
                        : "Selecione uma prova para ver os detalhes ou digite 0 para voltar:",
                exams.size());
        if (option > 0) {
            ExamSummaryReport selectedExam = exams.get(option - 1);
            if (pending) {
                showGradingMenu(classGroupReport.getCode(), selectedExam.getExamCode());
            } else {
                showCompletedExamDetails(classGroupReport.getCode(), selectedExam);
            }
        }
    }

    protected void showCompletedExamDetails(String classGroupCode, ExamSummaryReport examReport) {
        ServiceResult<List<EvaluationReport>> result = reportService.generateEvaluationReportsForExam(
                classGroupCode, examReport.getExamCode());
        if (!result.getSuccess()) {
            printError(result.getMessage());
            return;
        }

        printHeader("Detalhes da prova concluída");
        printInfo("Data: " + examReport.getDate());
        printInfo("Disciplina: " + examReport.getSubject());
        for (EvaluationReport evaluation : result.getData()) {
            printInfo("%s | Presença: %s | Nota: %s".formatted(
                    evaluation.getStudentName(),
                    Boolean.TRUE.equals(evaluation.getAttendance()) ? "Presente" : "Ausente",
                    evaluation.getGrade() == null ? "N/D" : "%.2f".formatted(evaluation.getGrade())));
        }
        waitForEnter("Pressione Enter para voltar aos detalhes da turma.");
    }

    private int promptForMenuSelection(String prompt, int itemCount) {
        while (true) {
            printOption(prompt);
            int option = getIntegerInput();
            if (option >= 0 && option <= itemCount) {
                return option;
            }
            printError("Digite um número entre 0 e %d.".formatted(itemCount));
        }
    }

    protected void showClassGroupStudents(String classGroupCode) {
        ServiceResult<List<StudentReport>> result = reportService.generateStudentReportsForClassGroup(classGroupCode);
        if (!result.getSuccess()) {
            printError(result.getMessage());
            return;
        }

        List<StudentReport> reports = result.getData();
        if (reports.isEmpty()) {
            printHeader("Turma - %s".formatted(classGroupCode));
            printInfo("Nenhum aluno está matriculado nesta turma.");
            waitForEnter("Pressione Enter para voltar aos detalhes da turma.");
            return;
        }

        boolean viewingStudents = true;
        while (viewingStudents) {
            printHeader("Turma - %s".formatted(classGroupCode));
            for (int i = 0; i < reports.size(); i++) {
                StudentReport student = reports.get(i);
                printOption("%d. %s (%s)".formatted(i + 1, student.getName(), student.getEnrollment()));
            }
            int option = promptForMenuSelection(
                    "Selecione um aluno para ver as avaliações ou digite 0 para voltar:",
                    reports.size());
            if (option == 0) {
                viewingStudents = false;
            } else {
                viewStudentEvaluations(reports.get(option - 1).getEnrollment());
            }
        }
    }

    protected void viewStudentEvaluations(String studentEnrollment) {
        printHeader("Avaliações do aluno");
        ServiceResult<String> classGroupCodeResult = classGroupService.getClassGroupCodeForStudent(
                teacher, studentEnrollment);
        if (!classGroupCodeResult.getSuccess()) {
            printError(classGroupCodeResult.getMessage());
        } else {
            ServiceResult<List<EvaluationReport>> result = reportService.generateStudentEvaluationReport(
                    classGroupCodeResult.getData(), studentEnrollment);
            if (!result.getSuccess()) {
                printError(result.getMessage());
            } else {
                List<EvaluationReport> evaluations = result.getData();
                String studentName = evaluations.isEmpty()
                        ? studentEnrollment
                        : evaluations.getFirst().getStudentName();
                printInfo("Avaliações de: " + studentName);
                for (int i = 0; i < evaluations.size(); i++) {
                    EvaluationReport evaluation = evaluations.get(i);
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
                if (evaluations.isEmpty()) {
                    printInfo("Nenhuma avaliação encontrada para este aluno.");
                }
            }
            waitForEnter("Pressione Enter para voltar à lista de alunos.");
        }
    }

    protected void showCreateExamMenu(String classGroupCode) {
        printHeader("Criar prova");
        printOption("Digite a data da prova (AAAA-MM-DD)");
        LocalDate examDate = getDateInput();
        printOption("Digite a disciplina da prova");
        String examSubject = getStringInput();

        ServiceResult<Integer> result = classGroupService.createExam(teacher, classGroupCode, examDate, examSubject);

        if (!result.getSuccess()) {
            printError(result.getMessage());
        } else {
            printInfo(result.getMessage());
            printInfo("Código da prova: " + result.getData());
            printInfo("");
            waitForEnter("Pressione Enter para voltar ao menu principal.");
        }
    }

    protected void showGradingMenu(String classGroupCode, int examCode) {
        boolean grading = true;
        while (grading) {
            ServiceResult<Exam> examResult = classGroupService.getExamByCode(
                    teacher, classGroupCode, examCode);
            if (!examResult.getSuccess()) {
                printError(examResult.getMessage());
                return;
            }

            Exam exam = examResult.getData();
            List<Evaluation> pendingEvaluations = exam.getEvaluations().stream()
                    .filter(Evaluation::isPending)
                    .toList();
            printHeader("Lançamento de notas - Prova %d".formatted(examCode));
            printInfo("Data: " + exam.getDate());
            printInfo("Disciplina: " + exam.getSubject());
            if (pendingEvaluations.isEmpty()) {
                printInfo("Esta prova não possui avaliações pendentes.");
                waitForEnter("Pressione Enter para voltar aos detalhes da turma.");
                return;
            }

            for (int i = 0; i < pendingEvaluations.size(); i++) {
                Evaluation evaluation = pendingEvaluations.get(i);
                String status = evaluation.getAttendance() == null
                        ? "Presença não registrada"
                        : "Presente, nota pendente";
                printOption("%d. %s (%s)".formatted(
                        i + 1,
                        evaluation.getStudent().getName(),
                        status));
            }
            int selectedEvaluation = promptForMenuSelection(
                    "Selecione um aluno para lançar a nota ou digite 0 para voltar:",
                    pendingEvaluations.size());
            if (selectedEvaluation == 0) {
                return;
            }

            int attendanceOption = promptForMenuSelection(
                    "1. Presente  2. Ausente  (0 para cancelar)",
                    2);
            if (attendanceOption == 0) {
                continue;
            }

            boolean attendance = attendanceOption == 1;
            Double grade = attendance ? promptForGrade() : null;
            Evaluation evaluation = pendingEvaluations.get(selectedEvaluation - 1);
            ServiceResult<Evaluation> assignmentResult = evaluationService.assignEvaluationResult(
                    teacher,
                    classGroupCode,
                    examCode,
                    evaluation,
                    attendance,
                    grade);
            if (!assignmentResult.getSuccess()) {
                printError(assignmentResult.getMessage());
            } else {
                printInfo(assignmentResult.getMessage());
            }
        }
    }

    private Double promptForGrade() {
        while (true) {
            printOption("Digite uma nota de 0 a 10:");
            String input = getStringInput();
            try {
                double grade = Double.parseDouble(input);
                if (Double.isFinite(grade) && grade >= 0 && grade <= 10) {
                    return grade;
                }
            } catch (NumberFormatException ignored) {
                // Prompt again for an invalid numeric grade.
            }
            printError("A nota deve ser um número de 0 a 10.");
        }
    }

}
