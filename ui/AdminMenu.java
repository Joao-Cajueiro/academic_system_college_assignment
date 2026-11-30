package ui;

import java.time.LocalDate;
import java.util.*;
import dto.*;
import model.*;
import service.*;

public class AdminMenu extends BaseMenu {
    private final Admin admin;
    private final StudentService studentService;
    private final TeacherService teacherService;
    private final CourseService courseService;
    private final EvaluationService evaluationService;

    protected AdminMenu(
            Admin user,
            Scanner scanner,
            ReportService reportService,
            ClassGroupService classGroupService,
            StudentService studentService,
            TeacherService teacherService,
            CourseService courseService,
            EvaluationService evaluationService) {
        super(scanner, reportService, classGroupService);
        this.admin = user;
        this.studentService = studentService;
        this.teacherService = teacherService;
        this.courseService = courseService;
        this.evaluationService = evaluationService;
    }

    protected void run() {
        boolean loggedIn = true;
        while (loggedIn) {
            printHeader("Menu do administrador");
            printOption("1. Usuários");
            printOption("2. Cursos");
            printOption("3. Turmas");
            printOption("4. Pendências");
            printOption("5. Sair");
            switch (getIntegerInput()) {
                case 1 -> showUsersMenu();
                case 2 -> showCoursesMenu();
                case 3 -> showClassGroupsMenu();
                case 4 -> showPendingOperations();
                case 5 -> loggedIn = false;
                default -> printError("Opção inválida. Tente novamente.");
            }
        }
    }

    private void showUsersMenu() {
        boolean viewing = true;
        while (viewing) {
            printHeader("Usuários");
            printOption("1. Cadastrar aluno");
            printOption("2. Cadastrar professor");
            printOption("3. Ver alunos");
            printOption("4. Ver professores");
            printOption("0. Voltar");
            int option = getIntegerInput();
            switch (option) {
                case 1 -> registerStudent();
                case 2 -> registerTeacher();
                case 3 -> viewStudents();
                case 4 -> viewTeachers();
                case 0 -> viewing = false;
                default -> printError("Opção inválida. Tente novamente.");
            }
        }
    }

    private void viewStudents() {
        List<Student> students = new ArrayList<>(
                reportService.getStudentRepository().getStudents().values());
        students.sort(Comparator.comparing(Student::getName));
        if (students.isEmpty()) {
            printHeader("Alunos");
            printInfo("Nenhum aluno cadastrado.");
            waitForEnter();
            return;
        }
        printHeader("Alunos");
        for (int i = 0; i < students.size(); i++) {
            Student student = students.get(i);
            printOption("%d. %s (%s)".formatted(i + 1, student.getName(), student.getEnrollment()));
        }
        int selected = promptForSelection("Selecione um aluno ou digite 0 para voltar:", students.size());
        if (selected > 0) {
            showStudentDetails(students.get(selected - 1));
        }
    }

    private void showStudentDetails(Student student) {
        printHeader("Dados do aluno");
        StudentReport report = student.generateReport();
        printInfo("Nome: " + report.getName());
        printInfo("Matrícula: " + report.getEnrollment());
        printInfo("Curso: " + report.getCourseName() + " (" + report.getCourseCode() + ")");
        ServiceResult<String> classCodeResult = classGroupService.getClassGroupCodeForStudent(
                admin, student.getEnrollment());
        if (classCodeResult.getSuccess()) {
            printInfo("Turma: " + classCodeResult.getData());
            printInfo("Provas:");
            ServiceResult<List<Exam>> examsResult = classGroupService.getExamsForClassGroup(
                    admin, classCodeResult.getData());
            if (examsResult.getSuccess()) {
                for (Exam exam : examsResult.getData()) {
                    printInfo("- %s: %s".formatted(exam.getDate(), exam.getSubject()));
                    for (Evaluation evaluation : exam.getEvaluations()) {
                        if (evaluation.getStudent().getEnrollment().equals(student.getEnrollment())) {
                            printInfo("  Presença: " + (evaluation.getAttendance() == null
                                    ? "Pendente"
                                    : evaluation.getAttendance() ? "Presente" : "Ausente"));
                            printInfo("  Nota: " + (evaluation.getGrade() == null
                                    ? "Pendente"
                                    : evaluation.getGrade()));
                        }
                    }
                }
            }
        } else {
            printInfo("Turma: Não matriculado");
        }
        printOption("1. Adicionar ou alterar turma");
        printOption("2. Remover da turma");
        printOption("0. Voltar");
        int option = getIntegerInput();
        if (option == 1) {
            addStudentToClassGroup(student);
        } else if (option == 2) {
            removeStudentFromClassGroup(student);
        }
    }

    private void viewTeachers() {
        List<Teacher> teachers = new ArrayList<>(
                reportService.getTeacherRepository().getTeachers().values());
        teachers.sort(Comparator.comparing(Teacher::getName));
        if (teachers.isEmpty()) {
            printHeader("Professores");
            printInfo("Nenhum professor cadastrado.");
            waitForEnter();
            return;
        }
        printHeader("Professores");
        for (int i = 0; i < teachers.size(); i++) {
            Teacher teacher = teachers.get(i);
            printOption("%d. %s (%s) - %s".formatted(
                    i + 1, teacher.getName(), teacher.getRegistration(), formatCourse(teacher.getSpecialty())));
        }
        int selected = promptForSelection("Selecione um professor ou digite 0 para voltar:", teachers.size());
        if (selected > 0) {
            Teacher teacher = teachers.get(selected - 1);
            TeacherReport report = teacher.generateReport();
            printHeader("Dados do professor");
            printInfo("Nome: " + report.getName());
            printInfo("Registro: " + report.getRegistration());
            printInfo("Especialidade: " + report.getSpecialty()
                    + " (" + report.getSpecialtyCode() + ")");
            waitForEnter();
        }
    }

    private void showCoursesMenu() {
        boolean viewing = true;
        while (viewing) {
            printHeader("Cursos");
            printOption("1. Cadastrar curso");
            printOption("2. Ver cursos");
            printOption("0. Voltar");
            int option = getIntegerInput();
            switch (option) {
                case 1 -> registerCourse();
                case 2 -> viewCourses();
                case 0 -> viewing = false;
                default -> printError("Opção inválida. Tente novamente.");
            }
        }
    }

    private void viewCourses() {
        List<Course> courses = new ArrayList<>(
                reportService.getCourseRepository().getCourses().values());
        courses.sort(Comparator.comparing(Course::getName));
        printHeader("Cursos");
        if (courses.isEmpty()) {
            printInfo("Nenhum curso cadastrado.");
        } else {
            for (Course course : courses) {
                CourseReport report = course.generateReport();
                printInfo("%s (%s): %dh".formatted(
                        report.getName(), report.getCode(), report.getStudyLoad()));
            }
        }
        waitForEnter();
    }

    private void showClassGroupsMenu() {
        boolean viewing = true;
        while (viewing) {
            printHeader("Turmas");
            printOption("1. Cadastrar turma");
            printOption("2. Ver turmas");
            printOption("3. Criar prova");
            printOption("4. Lançar ou editar resultado da prova");
            printOption("0. Voltar");
            int option = getIntegerInput();
            switch (option) {
                case 1 -> createClassGroup();
                case 2 -> viewClassGroups();
                case 3 -> createExam();
                case 4 -> assignOrEditExamResult();
                case 0 -> viewing = false;
                default -> printError("Opção inválida. Tente novamente.");
            }
        }
    }

    private void viewClassGroups() {
        List<ClassGroup> groups = new ArrayList<>(
                reportService.getClassGroupRepository().getClassGroups().values());
        groups.sort(Comparator.comparing(ClassGroup::getCode));
        if (groups.isEmpty()) {
            printHeader("Turmas");
            printInfo("Nenhuma turma cadastrada.");
            waitForEnter();
            return;
        }
        printHeader("Turmas");
        for (int i = 0; i < groups.size(); i++) {
            ClassGroup group = groups.get(i);
            printOption("%d. %s | %s | Alunos: %d | Professor: %s".formatted(
                    i + 1,
                    group.getCode(),
                    group.getCourse().getName(),
                    group.getStudentList().size(),
                    group.getTeacher() == null ? "Não atribuído" : group.getTeacher().getName()));
        }
        int selected = promptForSelection("Selecione uma turma ou digite 0 para voltar:", groups.size());
        if (selected > 0) {
            showClassGroupDetails(groups.get(selected - 1));
        }
    }

    private void showClassGroupDetails(ClassGroup group) {
        printHeader("Turma " + group.getCode());
        printInfo("Curso: " + group.getCourse().getName() + " (" + group.getCourse().getCode() + ")");
        printInfo("Professor: " + (group.getTeacher() == null ? "Não atribuído" : group.getTeacher().getName()));
        printInfo("Alunos: " + group.getStudentList().size());
        printInfo("Provas: " + group.getExams().size());
        printOption("1. Ver alunos");
        printOption("2. Ver provas");
        printOption("0. Voltar");
        int option = getIntegerInput();
        if (option == 1) {
            for (int i = 0; i < group.getStudentList().size(); i++) {
                Student student = group.getStudentList().get(i);
                printOption("%d. %s (%s)".formatted(i + 1, student.getName(), student.getEnrollment()));
            }
            int selected = promptForSelection("Selecione um aluno ou digite 0 para voltar:",
                    group.getStudentList().size());
            if (selected > 0) {
                showStudentDetails(group.getStudentList().get(selected - 1));
            }
        } else if (option == 2) {
            showClassGroupExams(group);
        }
    }

    private void showClassGroupExams(ClassGroup group) {
        ServiceResult<List<ExamSummaryReport>> result = reportService.generateExamReportsForClassGroup(
                group.getCode());
        if (!result.getSuccess()) {
            printError(result.getMessage());
            return;
        }

        List<ExamSummaryReport> exams = result.getData();
        if (exams.isEmpty()) {
            printHeader("Provas - " + group.getCode());
            printInfo("Nenhuma prova cadastrada.");
            waitForEnter();
            return;
        }

        printHeader("Provas - " + group.getCode());
        for (int i = 0; i < exams.size(); i++) {
            ExamSummaryReport exam = exams.get(i);
            printOption("%d. Código: %d | %s | %s | Alunos: %d".formatted(
                    i + 1,
                    exam.getExamCode(),
                    exam.getDate(),
                    exam.getSubject(),
                    exam.getAssignedStudentAmount()));
        }
        int selected = promptForSelection("Selecione uma prova para ver os detalhes:", exams.size());
        if (selected > 0) {
            showExamDetails(group.getCode(), exams.get(selected - 1));
        }
    }

    private void showExamDetails(String classGroupCode, ExamSummaryReport exam) {
        ServiceResult<List<EvaluationReport>> result = reportService.generateEvaluationReportsForExam(
                classGroupCode, exam.getExamCode());
        if (!result.getSuccess()) {
            printError(result.getMessage());
            return;
        }

        printHeader("Detalhes da prova");
        printInfo("Data: " + exam.getDate());
        printInfo("Disciplina: " + exam.getSubject());
        if (result.getData().isEmpty()) {
            printInfo("Nenhum aluno está inscrito nesta prova.");
        }
        for (EvaluationReport evaluation : result.getData()) {
            String attendance = evaluation.getAttendance() == null
                    ? "Pendente"
                    : Boolean.TRUE.equals(evaluation.getAttendance()) ? "Presente" : "Ausente";
            String grade = evaluation.getAttendance() == null
                    ? "Pendente"
                    : Boolean.FALSE.equals(evaluation.getAttendance())
                            ? "N/D"
                            : evaluation.getGrade() == null
                                    ? "Pendente"
                                    : "%.2f".formatted(evaluation.getGrade());
            printInfo("%s | Presença: %s | Nota: %s".formatted(
                    evaluation.getStudentName(), attendance, grade));
        }
        waitForEnter();
    }

    private void showPendingOperations() {
        boolean viewing = true;
        while (viewing) {
            List<Student> studentsWithoutClass = getStudentsWithoutClass();
            List<Teacher> teachersWithoutClass = getTeachersWithoutClass();
            List<ClassGroup> groupsWithoutTeacher = getClassGroupsWithoutTeacher();
            List<ClassGroup> groupsWithoutStudents = getClassGroupsWithoutStudents();

            printHeader("Pendências");
            if (studentsWithoutClass.isEmpty() && teachersWithoutClass.isEmpty()
                    && groupsWithoutTeacher.isEmpty() && groupsWithoutStudents.isEmpty()) {
                printInfo("Nenhuma pendência encontrada.");
                waitForEnter();
                return;
            }

            int nextOption = 1;
            int studentsOption = -1;
            int teachersOption = -1;
            int groupsWithoutTeacherOption = -1;
            int groupsWithoutStudentsOption = -1;
            if (!studentsWithoutClass.isEmpty()) {
                studentsOption = nextOption;
                printOption("%d. Alunos sem turma: %d".formatted(
                        nextOption++, studentsWithoutClass.size()));
            }
            if (!teachersWithoutClass.isEmpty()) {
                teachersOption = nextOption;
                printOption("%d. Professores sem turma: %d".formatted(
                        nextOption++, teachersWithoutClass.size()));
            }
            if (!groupsWithoutTeacher.isEmpty()) {
                groupsWithoutTeacherOption = nextOption;
                printOption("%d. Turmas sem professor: %d".formatted(
                        nextOption++, groupsWithoutTeacher.size()));
            }
            if (!groupsWithoutStudents.isEmpty()) {
                groupsWithoutStudentsOption = nextOption;
                printOption("%d. Turmas sem alunos: %d".formatted(
                        nextOption++, groupsWithoutStudents.size()));
            }
            printOption("0. Voltar");

            int selected = promptForSelection("Selecione uma pendência para revisar:", nextOption - 1);
            if (selected == 0) {
                viewing = false;
            } else if (selected == studentsOption) {
                reviewStudentsWithoutClass(studentsWithoutClass);
            } else if (selected == teachersOption) {
                reviewTeachersWithoutClass(teachersWithoutClass);
            } else if (selected == groupsWithoutTeacherOption) {
                reviewClassGroupsWithoutTeacher(groupsWithoutTeacher);
            } else if (selected == groupsWithoutStudentsOption) {
                reviewClassGroupsWithoutStudents(groupsWithoutStudents);
            }
        }
    }

    private List<Student> getStudentsWithoutClass() {
        List<Student> students = new ArrayList<>();
        for (Student student : reportService.getStudentRepository().getStudents().values()) {
            if (reportService.getClassGroupRepository()
                    .getClassGroupCodeForStudent(student.getEnrollment()).isEmpty()) {
                students.add(student);
            }
        }
        students.sort(Comparator.comparing(Student::getName));
        return students;
    }

    private List<Teacher> getTeachersWithoutClass() {
        List<Teacher> teachers = new ArrayList<>();
        for (Teacher teacher : reportService.getTeacherRepository().getTeachers().values()) {
            boolean assigned = reportService.getClassGroupRepository().getClassGroups().values().stream()
                    .anyMatch(group -> group.getTeacher() != null
                            && group.getTeacher().getRegistration().equals(teacher.getRegistration()));
            if (!assigned) {
                teachers.add(teacher);
            }
        }
        teachers.sort(Comparator.comparing(Teacher::getName));
        return teachers;
    }

    private List<ClassGroup> getClassGroupsWithoutTeacher() {
        List<ClassGroup> groups = new ArrayList<>();
        for (ClassGroup group : reportService.getClassGroupRepository().getClassGroups().values()) {
            if (group.getTeacher() == null) {
                groups.add(group);
            }
        }
        groups.sort(Comparator.comparing(ClassGroup::getCode));
        return groups;
    }

    private List<ClassGroup> getClassGroupsWithoutStudents() {
        List<ClassGroup> groups = new ArrayList<>();
        for (ClassGroup group : reportService.getClassGroupRepository().getClassGroups().values()) {
            if (group.getStudentList().isEmpty()) {
                groups.add(group);
            }
        }
        groups.sort(Comparator.comparing(ClassGroup::getCode));
        return groups;
    }

    private void reviewStudentsWithoutClass(List<Student> students) {
        printHeader("Alunos sem turma");
        for (int i = 0; i < students.size(); i++) {
            Student student = students.get(i);
            printOption("%d. %s - %s (%s)".formatted(i + 1, student.getName(),
                    student.getCourse().getName(), student.getEnrollment()));
        }
        int selected = promptForSelection("Selecione um aluno para matricular:", students.size());
        if (selected > 0) {
            addStudentToMatchingClassGroup(students.get(selected - 1));
        }
    }

    private void reviewTeachersWithoutClass(List<Teacher> teachers) {
        printHeader("Professores sem turma");
        for (int i = 0; i < teachers.size(); i++) {
            Teacher teacher = teachers.get(i);
            printOption("%d. %s (%s) - %s".formatted(
                    i + 1, teacher.getName(), teacher.getRegistration(), formatCourse(teacher.getSpecialty())));
        }
        int selected = promptForSelection("Selecione um professor para atribuir:", teachers.size());
        if (selected > 0) {
            assignTeacherToAvailableClassGroup(teachers.get(selected - 1));
        }
    }

    private void reviewClassGroupsWithoutTeacher(List<ClassGroup> groups) {
        printHeader("Turmas sem professor");
        for (int i = 0; i < groups.size(); i++) {
            ClassGroup group = groups.get(i);
            printOption("%d. %s - %s".formatted(i + 1, group.getCode(), group.getCourse().getName()));
        }
        int selected = promptForSelection("Selecione uma turma:", groups.size());
        if (selected > 0) {
            assignTeacherToClassGroup(groups.get(selected - 1));
        }
    }

    private void reviewClassGroupsWithoutStudents(List<ClassGroup> groups) {
        printHeader("Turmas sem alunos");
        for (int i = 0; i < groups.size(); i++) {
            ClassGroup group = groups.get(i);
            printOption("%d. %s - %s".formatted(i + 1, group.getCode(), group.getCourse().getName()));
        }
        int selected = promptForSelection("Selecione uma turma:", groups.size());
        if (selected > 0) {
            addMatchingStudentToClassGroup(groups.get(selected - 1));
        }
    }

    private void addStudentToMatchingClassGroup(Student student) {
        List<ClassGroup> groups = getClassGroupsForStudent(student);
        if (groups.isEmpty()) {
            printInfo("Não há turmas disponíveis para o curso deste aluno.");
            waitForEnter();
            return;
        }
        printHeader("Turmas de " + student.getCourse().getName());
        for (int i = 0; i < groups.size(); i++) {
            ClassGroup group = groups.get(i);
            printOption("%d. %s - %s".formatted(i + 1, group.getCode(), group.getCourse().getName()));
        }
        int selected = promptForSelection("Selecione uma turma:", groups.size());
        if (selected > 0) {
            printServiceResult(classGroupService.addStudent(
                    admin, student.getEnrollment(), groups.get(selected - 1).getCode()));
        }
    }

    private void addMatchingStudentToClassGroup(ClassGroup group) {
        List<Student> students = getStudentsWithoutClass().stream()
                .filter(student -> student.getCourse().getCode().equals(group.getCourse().getCode()))
                .toList();
        if (students.isEmpty()) {
            printInfo("Não há alunos sem turma disponíveis para o curso desta turma.");
            waitForEnter();
            return;
        }
        printHeader("Alunos da turma " + group.getCode());
        for (int i = 0; i < students.size(); i++) {
            Student student = students.get(i);
            printOption("%d. %s - %s (%s)".formatted(i + 1, student.getName(),
                    student.getCourse().getName(), student.getEnrollment()));
        }
        int selected = promptForSelection("Selecione um aluno para matricular:", students.size());
        if (selected > 0) {
            printServiceResult(classGroupService.addStudent(
                    admin, students.get(selected - 1).getEnrollment(), group.getCode()));
        }
    }

    private void assignTeacherToAvailableClassGroup(Teacher teacher) {
        List<ClassGroup> groups = getClassGroupsWithoutTeacher().stream()
                .filter(group -> group.getCourse().getCode().equals(teacher.getSpecialty().getCode()))
                .toList();
        if (groups.isEmpty()) {
            printInfo("Não há turmas sem professor disponíveis.");
            waitForEnter();
            return;
        }
        printHeader("Turmas disponíveis para " + teacher.getName());
        for (int i = 0; i < groups.size(); i++) {
            ClassGroup group = groups.get(i);
            printOption("%d. %s - %s".formatted(i + 1, group.getCode(), group.getCourse().getName()));
        }
        int selected = promptForSelection("Selecione uma turma:", groups.size());
        if (selected > 0) {
            printServiceResult(classGroupService.assignTeacherToClassGroup(
                    admin, teacher.getRegistration(), groups.get(selected - 1).getCode()));
        }
    }

    private void assignTeacherToClassGroup(ClassGroup group) {
        List<Teacher> teachers = new ArrayList<>(
                reportService.getTeacherRepository().getTeachers().values());
        teachers.removeIf(teacher -> teacher.getSpecialty() == null
                || !teacher.getSpecialty().getCode().equals(group.getCourse().getCode()));
        teachers.sort(Comparator.comparing(Teacher::getName));
        if (teachers.isEmpty()) {
            printInfo("Nenhum professor cadastrado.");
            waitForEnter();
            return;
        }
        printHeader("Atribuir professor à turma " + group.getCode());
        for (int i = 0; i < teachers.size(); i++) {
            Teacher teacher = teachers.get(i);
            printOption("%d. %s (%s) - %s".formatted(
                    i + 1, teacher.getName(), teacher.getRegistration(), formatCourse(teacher.getSpecialty())));
        }
        int selected = promptForSelection("Selecione um professor:", teachers.size());
        if (selected > 0) {
            printServiceResult(classGroupService.assignTeacherToClassGroup(
                    admin, teachers.get(selected - 1).getRegistration(), group.getCode()));
        }
    }

    protected void registerStudent() {
        printHeader("Cadastrar aluno");
        printOption("Nome:");
        String name = getStringInput();
        printOption("Nome de usuário:");
        String username = getStringInput();
        printOption("Senha:");
        String password = getStringInput();

        List<Course> courses = new ArrayList<>(
                reportService.getCourseRepository().getCourses().values());
        courses.sort(Comparator.comparing(Course::getName));
        if (courses.isEmpty()) {
            printError("Cadastre um curso antes de cadastrar um aluno.");
            return;
        }
        for (int i = 0; i < courses.size(); i++) {
            printOption("%d. %s (%s)".formatted(i + 1, courses.get(i).getName(), courses.get(i).getCode()));
        }
        int courseIndex = promptForSelection("Selecione um curso:", courses.size());
        if (courseIndex == 0) {
            return;
        }
        ServiceResult<Student> result = studentService.registerStudent(
                name, username, courses.get(courseIndex - 1), password);
        printServiceResult(result);
        if (result.getSuccess()) {
            printOption("Matricular agora?");
            printOption("1. Sim");
            printOption("2. Não");
            if (getIntegerInput() == 1) {
                addStudentToClassGroup(result.getData());
            }
        }
    }

    protected void addStudentToClassGroup() {
        List<Student> students = new ArrayList<>(
                reportService.getStudentRepository().getStudents().values());
        if (students.isEmpty()) {
            printError("Nenhum aluno cadastrado.");
            return;
        }
        printHeader("Selecionar aluno");
        for (int i = 0; i < students.size(); i++) {
            printOption("%d. %s (%s)".formatted(i + 1, students.get(i).getName(), students.get(i).getEnrollment()));
        }
        int selected = promptForSelection("Selecione um aluno:", students.size());
        if (selected > 0) {
            addStudentToClassGroup(students.get(selected - 1));
        }
    }

    private void addStudentToClassGroup(Student student) {
        List<ClassGroup> groups = getClassGroupsForStudent(student);
        if (groups.isEmpty()) {
            printInfo("Não há turmas disponíveis para o curso deste aluno.");
            waitForEnter();
            return;
        }
        printHeader("Turmas de " + student.getCourse().getName());
        for (int i = 0; i < groups.size(); i++) {
            printOption("%d. %s - %s".formatted(i + 1, groups.get(i).getCode(),
                    groups.get(i).getCourse().getName()));
        }
        int selected = promptForSelection("Selecione uma turma:", groups.size());
        if (selected > 0) {
            printServiceResult(classGroupService.addStudent(
                    admin, student.getEnrollment(), groups.get(selected - 1).getCode()));
        }
    }

    private List<ClassGroup> getClassGroupsForStudent(Student student) {
        return reportService.getClassGroupRepository().getClassGroups().values().stream()
                .filter(group -> group.getCourse() != null
                        && student.getCourse() != null
                        && group.getCourse().getCode().equals(student.getCourse().getCode()))
                .sorted(Comparator.comparing(ClassGroup::getCode))
                .toList();
    }

    protected void removeStudentFromClassGroup() {
        List<Student> students = new ArrayList<>(
                reportService.getStudentRepository().getStudents().values());
        if (students.isEmpty()) {
            printError("Nenhum aluno cadastrado.");
            return;
        }
        for (int i = 0; i < students.size(); i++) {
            printOption("%d. %s (%s)".formatted(i + 1, students.get(i).getName(), students.get(i).getEnrollment()));
        }
        int selected = promptForSelection("Selecione um aluno:", students.size());
        if (selected > 0) {
            removeStudentFromClassGroup(students.get(selected - 1));
        }
    }

    private void removeStudentFromClassGroup(Student student) {
        ServiceResult<String> classCode = classGroupService.getClassGroupCodeForStudent(
                admin, student.getEnrollment());
        if (!classCode.getSuccess()) {
            printError(classCode.getMessage());
            return;
        }
        printServiceResult(classGroupService.removeStudent(
                admin, student.getEnrollment(), classCode.getData()));
    }

    protected void registerTeacher() {
        printHeader("Cadastrar professor");
        printOption("Nome:");
        String name = getStringInput();

        Course specialty = selectOrRegisterTeacherSpecialty();
        if (specialty == null) {
            return;
        }

        printOption("Registro:");
        String registration = getStringInput();
        printOption("Nome de usuário:");
        String username = getStringInput();
        printOption("Senha:");
        String password = getStringInput();
        ServiceResult<Teacher> result = teacherService.registerTeacher(
                name, specialty, registration, username, password);
        if (!result.getSuccess()) {
            printError(result.getMessage());
            return;
        }
        printInfo(result.getMessage());
        offerClassGroupAssignment(result.getData());
    }

    private Course selectOrRegisterTeacherSpecialty() {
        List<Course> courses = new ArrayList<>(
                reportService.getCourseRepository().getCourses().values());
        courses.sort(Comparator.comparing(Course::getName));
        printHeader("Selecionar especialidade do professor");
        for (int i = 0; i < courses.size(); i++) {
            Course course = courses.get(i);
            printOption("%d. %s (%s)".formatted(i + 1, course.getName(), course.getCode()));
        }
        printOption("%d. Cadastrar um novo curso".formatted(courses.size() + 1));

        int selection = promptForSelection(
                "Selecione um curso para especialidade ou digite 0 para cancelar:",
                courses.size() + 1);
        if (selection == 0) {
            printInfo("Cadastro do professor cancelado.");
            return null;
        }
        if (selection <= courses.size()) {
            return courses.get(selection - 1);
        }

        ServiceResult<Course> result = registerCourseAndReturn();
        if (!result.getSuccess()) {
            printError("Cadastro do professor cancelado porque o curso não foi cadastrado.");
            return null;
        }
        printInfo("Novo curso selecionado como especialidade do professor.");
        return result.getData();
    }

    private void offerClassGroupAssignment(Teacher teacher) {
        List<ClassGroup> groups = getClassGroupsWithoutTeacher().stream()
                .filter(group -> group.getCourse().getCode().equals(teacher.getSpecialty().getCode()))
                .toList();
        if (groups.isEmpty()) {
            printInfo("Não há turmas disponíveis; o professor ficará sem turma atribuída.");
            waitForEnter();
            return;
        }
        printHeader("Atribuir turma");
        for (int i = 0; i < groups.size(); i++) {
            ClassGroup group = groups.get(i);
            printOption("%d. %s - %s".formatted(i + 1, group.getCode(), group.getCourse().getName()));
        }
        printOption("%d. Nenhuma turma (deixar sem atribuição)".formatted(groups.size() + 1));
        int selected = promptForSelection("Selecione uma turma ou deixe o professor sem atribuição:",
                groups.size() + 1);
        if (selected > 0 && selected <= groups.size()) {
            printServiceResult(classGroupService.assignTeacherToClassGroup(
                    admin, teacher.getRegistration(), groups.get(selected - 1).getCode()));
        } else {
            printInfo("Professor cadastrado sem turma atribuída.");
            waitForEnter();
        }
    }

    protected void registerCourse() {
        registerCourseAndReturn();
    }

    private ServiceResult<Course> registerCourseAndReturn() {
        printHeader("Cadastrar curso");
        printOption("1. Presencial");
        printOption("2. On-line");
        int type = promptForSelection("Selecione o tipo de curso:", 2);
        if (type == 0) {
            return new ServiceResult<>(false, "Cadastro do curso cancelado.", null);
        }
        printOption("Nome:");
        String name = getStringInput();
        printOption("Código:");
        String code = getStringInput();
        printOption("Carga horária:");
        int studyLoad = getIntegerInput();
        ServiceResult<Course> result;
        if (type == 1) {
            printOption("Sala:");
            String classroom = getStringInput();
            result = courseService.registerInPersonCourse(name, code, studyLoad, classroom);
        } else {
            printOption("Plataforma:");
            String platform = getStringInput();
            result = courseService.registerOnlineCourse(name, code, studyLoad, platform);
        }
        printServiceResult(result);
        return result;
    }

    protected void createClassGroup() {
        List<Teacher> teachers = new ArrayList<>(
                reportService.getTeacherRepository().getTeachers().values());
        List<Course> courses = new ArrayList<>(
                reportService.getCourseRepository().getCourses().values());
        if (courses.isEmpty()) {
            printError("Cadastre um curso primeiro.");
            return;
        }
        printHeader("Criar turma");
        courses.sort(Comparator.comparing(Course::getName));
        for (int i = 0; i < courses.size(); i++) {
            Course course = courses.get(i);
            printOption("%d. %s (%s)".formatted(i + 1, course.getName(), course.getCode()));
        }
        int courseIndex = promptForSelection("Selecione um curso:", courses.size());
        if (courseIndex == 0) {
            return;
        }

        Course selectedCourse = courses.get(courseIndex - 1);
        teachers.removeIf(teacher -> teacher.getSpecialty() == null
                || !teacher.getSpecialty().getCode().equals(selectedCourse.getCode()));
        teachers.sort(Comparator.comparing(Teacher::getName));
        for (int i = 0; i < teachers.size(); i++) {
            Teacher teacher = teachers.get(i);
            printOption("%d. %s (%s)".formatted(i + 1, teacher.getName(),
                    formatCourse(teacher.getSpecialty())));
        }
        printOption("%d. Nenhum professor (deixar a turma sem atribuição)".formatted(teachers.size() + 1));
        int teacherIndex = promptForSelection("Selecione um professor ou deixe a turma sem atribuição:",
                teachers.size() + 1);
        if (teacherIndex > 0) {
            String teacherRegistration = teacherIndex <= teachers.size()
                    ? teachers.get(teacherIndex - 1).getRegistration()
                    : null;
            printServiceResult(classGroupService.registerClassGroup(
                    admin, teacherRegistration, courses.get(courseIndex - 1).getCode()));
        }
    }

    protected void createExam() {
        List<ClassGroup> groups = new ArrayList<>(
                reportService.getClassGroupRepository().getClassGroups().values());
        if (groups.isEmpty()) {
            printError("Nenhuma turma cadastrada.");
            return;
        }
        printHeader("Criar prova");
        for (int i = 0; i < groups.size(); i++) {
            printOption("%d. %s - %s".formatted(i + 1, groups.get(i).getCode(),
                    groups.get(i).getCourse().getName()));
        }
        int selected = promptForSelection("Selecione uma turma:", groups.size());
        if (selected == 0) {
            return;
        }
        ClassGroup group = groups.get(selected - 1);
        if (group.getStudentList().isEmpty()) {
            printError("Não é possível criar uma prova para uma turma sem alunos.");
            return;
        }
        printOption("Data da prova (AAAA-MM-DD):");
        LocalDate date = getDateInput();
        printOption("Disciplina da prova:");
        String subject = getStringInput();
        printServiceResult(classGroupService.createExam(
                admin, group.getCode(), date, subject));
    }

    protected void assignOrEditExamResult() {
        List<ClassGroup> groups = new ArrayList<>(
                reportService.getClassGroupRepository().getClassGroups().values());
        if (groups.isEmpty()) {
            printError("Nenhuma turma cadastrada.");
            return;
        }
        for (int i = 0; i < groups.size(); i++) {
            ClassGroup group = groups.get(i);
            long pendingTests = group.getExams().stream()
                    .flatMap(exam -> exam.getEvaluations().stream())
                    .filter(Evaluation::isPending)
                    .count();
            printOption("%d. %s (%s) - %d provas pendentes".formatted(
                    i + 1, group.getCourse().getName(), group.getCode(), pendingTests));
        }
        int groupIndex = promptForSelection("Selecione uma turma:", groups.size());
        if (groupIndex == 0) {
            return;
        }
        ClassGroup group = groups.get(groupIndex - 1);
        if (group.getExams().isEmpty()) {
            printError("Nenhuma prova cadastrada para esta turma.");
            return;
        }
        for (int i = 0; i < group.getExams().size(); i++) {
            Exam exam = group.getExams().get(i);
            printOption("%d. %s - %s".formatted(i + 1, exam.getDate(), exam.getSubject()));
        }
        int examIndex = promptForSelection("Selecione uma prova:", group.getExams().size());
        if (examIndex == 0) {
            return;
        }
        Exam exam = group.getExams().get(examIndex - 1);
        for (int i = 0; i < exam.getEvaluations().size(); i++) {
            Evaluation evaluation = exam.getEvaluations().get(i);
            printOption("%d. %s".formatted(i + 1, evaluation.getStudent().getName()));
        }
        int evaluationIndex = promptForSelection(
                "Selecione um aluno:", exam.getEvaluations().size());
        if (evaluationIndex == 0) {
            return;
        }
        Evaluation evaluation = exam.getEvaluations().get(evaluationIndex - 1);
        int attendanceOption = promptForSelection(
                "1. Presente  2. Ausente  0. Cancelar", 2);
        if (attendanceOption == 0) {
            return;
        }
        boolean attendance = attendanceOption == 1;
        Double grade = null;
        if (attendance) {
            while (true) {
                printOption("Nota (de 0 a 10):");
                try {
                    grade = Double.parseDouble(getStringInput());
                    if (Double.isFinite(grade) && grade >= 0 && grade <= 10) {
                        break;
                    }
                } catch (NumberFormatException ignored) {
                    // Prompt again.
                }
                printError("A nota deve ser um número de 0 a 10.");
            }
        }
        printServiceResult(evaluationService.assignEvaluationResult(
                admin, group.getCode(),
                groupIndexToExamCode(group, exam),
                evaluation, attendance, grade));
    }

    private int groupIndexToExamCode(ClassGroup group, Exam exam) {
        for (java.util.Map.Entry<Integer, Exam> entry : group.getExamsByCode().entrySet()) {
            if (entry.getValue() == exam) {
                return entry.getKey();
            }
        }
        return -1;
    }

    protected void viewReports() {
        printHeader("Relatórios");
        printOption("1. Cursos");
        printOption("2. Alunos");
        printOption("3. Professores");
        printOption("4. Turmas");
        printOption("5. Provas");
        int option = getIntegerInput();
        switch (option) {
            case 1 -> viewCourses();
            case 2 -> viewStudents();
            case 3 -> viewTeachers();
            case 4 -> viewClassGroups();
            case 5 -> viewAllExams();
            default -> printError("Opção inválida. Tente novamente.");
        }
    }

    private void viewAllExams() {
        List<ClassGroup> groups = new ArrayList<>(
                reportService.getClassGroupRepository().getClassGroups().values());
        printHeader("Provas cadastradas");
        if (groups.isEmpty()) {
            printInfo("Nenhuma turma cadastrada.");
        } else {
            for (ClassGroup group : groups) {
                printInfo("Turma " + group.getCode() + ":");
                if (group.getExams().isEmpty()) {
                    printInfo("  Nenhuma prova.");
                } else {
                    for (Exam exam : group.getExams()) {
                        printInfo("  " + exam.getDate() + " - " + exam.getSubject());
                    }
                }
            }
        }
        waitForEnter();
    }

    private int promptForSelection(String prompt, int itemCount) {
        while (true) {
            printOption(prompt);
            int option = getIntegerInput();
            if (option >= 0 && option <= itemCount) {
                return option;
            }
            printError("Digite um número entre 0 e %d.".formatted(itemCount));
        }
    }

    private String formatCourse(Course course) {
        if (course == null) {
            return "Não atribuído";
        }
        return course.getName() + " (" + course.getCode() + ")";
    }

    private <T> void printServiceResult(ServiceResult<T> result) {
        if (result.getSuccess()) {
            printInfo(result.getMessage());
        } else {
            printError(result.getMessage());
        }
        if (result.getData() != null) {
            waitForEnter();
        }
    }
}
