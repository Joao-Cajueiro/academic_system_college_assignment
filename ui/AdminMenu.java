package ui;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import dto.CourseReport;
import dto.EvaluationReport;
import dto.ExamSummaryReport;
import dto.StudentReport;
import dto.TeacherReport;
import model.Admin;
import model.ClassGroup;
import model.Course;
import model.Evaluation;
import model.Exam;
import model.Student;
import model.Teacher;
import service.ClassGroupService;
import service.CourseService;
import service.EvaluationService;
import service.ReportService;
import service.ServiceResult;
import service.StudentService;
import service.TeacherService;

public class AdminMenu extends BaseMenu {
    private final Admin admin;
    private final StudentService studentService;
    private final TeacherService teacherService;
    private final CourseService courseService;

    protected AdminMenu(Admin user, ReportService reportService, ClassGroupService classGroupService) {
        this(user, reportService, classGroupService,
                new EvaluationService(reportService.getClassGroupRepository()));
    }

    protected AdminMenu(Admin user, ReportService reportService, ClassGroupService classGroupService,
            EvaluationService evaluationService) {
        super(reportService, classGroupService, Optional.of(evaluationService));
        this.admin = user;
        this.studentService = new StudentService(reportService.getStudentRepository());
        this.teacherService = new TeacherService(reportService.getTeacherRepository());
        this.courseService = new CourseService(reportService.getCourseRepository());
    }

    protected void run() {
        boolean loggedIn = true;
        while (loggedIn) {
            printHeader("Admin Menu");
            printOption("1. Users");
            printOption("2. Courses");
            printOption("3. Class Groups");
            printOption("4. Pending Operations");
            printOption("5. Logout");
            switch (getIntegerInput()) {
                case 1 -> showUsersMenu();
                case 2 -> showCoursesMenu();
                case 3 -> showClassGroupsMenu();
                case 4 -> showPendingOperations();
                case 5 -> loggedIn = false;
                default -> printError("Invalid option. Try again.");
            }
        }
    }

    private void showUsersMenu() {
        boolean viewing = true;
        while (viewing) {
            printHeader("Users");
            printOption("1. Register Student");
            printOption("2. Register Teacher");
            printOption("3. View Students");
            printOption("4. View Teachers");
            printOption("0. Back");
            int option = getIntegerInput();
            switch (option) {
                case 1 -> registerStudent();
                case 2 -> registerTeacher();
                case 3 -> viewStudents();
                case 4 -> viewTeachers();
                case 0 -> viewing = false;
                default -> printError("Invalid option. Try again.");
            }
        }
    }

    private void viewStudents() {
        List<Student> students = new ArrayList<>(
                reportService.getStudentRepository().getStudents().values());
        students.sort(Comparator.comparing(Student::getName));
        if (students.isEmpty()) {
            printHeader("Students");
            printInfo("No students registered.");
            waitForEnter();
            return;
        }
        printHeader("Students");
        for (int i = 0; i < students.size(); i++) {
            Student student = students.get(i);
            printOption("%d. %s (%s)".formatted(i + 1, student.getName(), student.getEnrollment()));
        }
        int selected = promptForSelection("Select a student or enter 0 to go back:", students.size());
        if (selected > 0) {
            showStudentDetails(students.get(selected - 1));
        }
    }

    private void showStudentDetails(Student student) {
        printHeader("Student Details");
        StudentReport report = student.generateReport();
        printInfo("Name: " + report.getName());
        printInfo("Enrollment: " + report.getEnrollment());
        printInfo("Course: " + report.getCourseName() + " (" + report.getCourseCode() + ")");
        ServiceResult<String> classCodeResult = classGroupService.getClassGroupCodeForStudent(
                admin, student.getEnrollment());
        if (classCodeResult.getSuccess()) {
            printInfo("Class Group: " + classCodeResult.getData());
            printInfo("Exams:");
            ServiceResult<List<Exam>> examsResult = classGroupService.getExamsForClassGroup(
                    admin, classCodeResult.getData());
            if (examsResult.getSuccess()) {
                for (Exam exam : examsResult.getData()) {
                    printInfo("- %s: %s".formatted(exam.getDate(), exam.getSubject()));
                    for (Evaluation evaluation : exam.getEvaluations()) {
                        if (evaluation.getStudent().getEnrollment().equals(student.getEnrollment())) {
                            printInfo("  Attendance: " + (evaluation.getAttendance() == null
                                    ? "Pending"
                                    : evaluation.getAttendance() ? "Present" : "Absent"));
                            printInfo("  Grade: " + (evaluation.getGrade() == null
                                    ? "Pending"
                                    : evaluation.getGrade()));
                        }
                    }
                }
            }
        } else {
            printInfo("Class Group: Not enrolled");
        }
        printOption("1. Add or change class");
        printOption("2. Remove from class");
        printOption("0. Back");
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
            printHeader("Teachers");
            printInfo("No teachers registered.");
            waitForEnter();
            return;
        }
        printHeader("Teachers");
        for (int i = 0; i < teachers.size(); i++) {
            Teacher teacher = teachers.get(i);
            printOption("%d. %s (%s) - %s".formatted(
                    i + 1, teacher.getName(), teacher.getRegistration(), formatCourse(teacher.getSpecialty())));
        }
        int selected = promptForSelection("Select a teacher or enter 0 to go back:", teachers.size());
        if (selected > 0) {
            Teacher teacher = teachers.get(selected - 1);
            TeacherReport report = teacher.generateReport();
            printHeader("Teacher Details");
            printInfo("Name: " + report.getName());
            printInfo("Registration: " + report.getRegistration());
            printInfo("Specialty: " + report.getSpecialty()
                    + " (" + report.getSpecialtyCode() + ")");
            waitForEnter();
        }
    }

    private void showCoursesMenu() {
        boolean viewing = true;
        while (viewing) {
            printHeader("Courses");
            printOption("1. Register Course");
            printOption("2. View Courses");
            printOption("0. Back");
            int option = getIntegerInput();
            switch (option) {
                case 1 -> registerCourse();
                case 2 -> viewCourses();
                case 0 -> viewing = false;
                default -> printError("Invalid option. Try again.");
            }
        }
    }

    private void viewCourses() {
        List<Course> courses = new ArrayList<>(
                reportService.getCourseRepository().getCourses().values());
        courses.sort(Comparator.comparing(Course::getName));
        printHeader("Courses");
        if (courses.isEmpty()) {
            printInfo("No courses registered.");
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
            printHeader("Class Groups");
            printOption("1. Register Class Group");
            printOption("2. View Class Groups");
            printOption("3. Create Exam");
            printOption("4. Assign or Edit Exam Result");
            printOption("0. Back");
            int option = getIntegerInput();
            switch (option) {
                case 1 -> createClassGroup();
                case 2 -> viewClassGroups();
                case 3 -> createExam();
                case 4 -> assignOrEditExamResult();
                case 0 -> viewing = false;
                default -> printError("Invalid option. Try again.");
            }
        }
    }

    private void viewClassGroups() {
        List<ClassGroup> groups = new ArrayList<>(
                reportService.getClassGroupRepository().getClassGroups().values());
        groups.sort(Comparator.comparing(ClassGroup::getCode));
        if (groups.isEmpty()) {
            printHeader("Class Groups");
            printInfo("No class groups registered.");
            waitForEnter();
            return;
        }
        printHeader("Class Groups");
        for (int i = 0; i < groups.size(); i++) {
            ClassGroup group = groups.get(i);
            printOption("%d. %s | %s | Students: %d | Teacher: %s".formatted(
                    i + 1,
                    group.getCode(),
                    group.getCourse().getName(),
                    group.getStudentList().size(),
                    group.getTeacher() == null ? "Not assigned" : group.getTeacher().getName()));
        }
        int selected = promptForSelection("Select a class group or enter 0 to go back:", groups.size());
        if (selected > 0) {
            showClassGroupDetails(groups.get(selected - 1));
        }
    }

    private void showClassGroupDetails(ClassGroup group) {
        printHeader("Class Group " + group.getCode());
        printInfo("Course: " + group.getCourse().getName() + " (" + group.getCourse().getCode() + ")");
        printInfo("Teacher: " + (group.getTeacher() == null ? "Not assigned" : group.getTeacher().getName()));
        printInfo("Students: " + group.getStudentList().size());
        printInfo("Exams: " + group.getExams().size());
        printOption("1. View Students");
        printOption("2. View Exams");
        printOption("0. Back");
        int option = getIntegerInput();
        if (option == 1) {
            for (int i = 0; i < group.getStudentList().size(); i++) {
                Student student = group.getStudentList().get(i);
                printOption("%d. %s (%s)".formatted(i + 1, student.getName(), student.getEnrollment()));
            }
            int selected = promptForSelection("Select a student or enter 0 to go back:",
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
            printHeader("Exams - " + group.getCode());
            printInfo("No exams registered.");
            waitForEnter();
            return;
        }

        printHeader("Exams - " + group.getCode());
        for (int i = 0; i < exams.size(); i++) {
            ExamSummaryReport exam = exams.get(i);
            printOption("%d. Exam code: %d | %s | %s | Students: %d".formatted(
                    i + 1,
                    exam.getExamCode(),
                    exam.getDate(),
                    exam.getSubject(),
                    exam.getAssignedStudentAmount()));
        }
        int selected = promptForSelection("Select an exam to see details:", exams.size());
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

        printHeader("Exam Details");
        printInfo("Date: " + exam.getDate());
        printInfo("Subject: " + exam.getSubject());
        if (result.getData().isEmpty()) {
            printInfo("No students are assigned to this exam.");
        }
        for (EvaluationReport evaluation : result.getData()) {
            String attendance = evaluation.getAttendance() == null
                    ? "Pending"
                    : Boolean.TRUE.equals(evaluation.getAttendance()) ? "Present" : "Absent";
            String grade = evaluation.getAttendance() == null
                    ? "Pending"
                    : Boolean.FALSE.equals(evaluation.getAttendance())
                            ? "N/A"
                            : evaluation.getGrade() == null
                                    ? "Pending"
                                    : "%.2f".formatted(evaluation.getGrade());
            printInfo("%s | Attendance: %s | Grade: %s".formatted(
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

            printHeader("Pending Operations");
            if (studentsWithoutClass.isEmpty() && teachersWithoutClass.isEmpty()
                    && groupsWithoutTeacher.isEmpty() && groupsWithoutStudents.isEmpty()) {
                printInfo("No pending operations.");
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
                printOption("%d. Students without a class: %d".formatted(
                        nextOption++, studentsWithoutClass.size()));
            }
            if (!teachersWithoutClass.isEmpty()) {
                teachersOption = nextOption;
                printOption("%d. Teachers without a class: %d".formatted(
                        nextOption++, teachersWithoutClass.size()));
            }
            if (!groupsWithoutTeacher.isEmpty()) {
                groupsWithoutTeacherOption = nextOption;
                printOption("%d. Class groups without a teacher: %d".formatted(
                        nextOption++, groupsWithoutTeacher.size()));
            }
            if (!groupsWithoutStudents.isEmpty()) {
                groupsWithoutStudentsOption = nextOption;
                printOption("%d. Class groups without students: %d".formatted(
                        nextOption++, groupsWithoutStudents.size()));
            }
            printOption("0. Back");

            int selected = promptForSelection("Select pending items to review:", nextOption - 1);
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
        printHeader("Students Without a Class");
        for (int i = 0; i < students.size(); i++) {
            Student student = students.get(i);
            printOption("%d. %s - %s (%s)".formatted(i + 1, student.getName(),
                    student.getCourse().getName(), student.getEnrollment()));
        }
        int selected = promptForSelection("Select a student to enroll:", students.size());
        if (selected > 0) {
            addStudentToMatchingClassGroup(students.get(selected - 1));
        }
    }

    private void reviewTeachersWithoutClass(List<Teacher> teachers) {
        printHeader("Teachers Without a Class");
        for (int i = 0; i < teachers.size(); i++) {
            Teacher teacher = teachers.get(i);
            printOption("%d. %s (%s) - %s".formatted(
                    i + 1, teacher.getName(), teacher.getRegistration(), formatCourse(teacher.getSpecialty())));
        }
        int selected = promptForSelection("Select a teacher to assign:", teachers.size());
        if (selected > 0) {
            assignTeacherToAvailableClassGroup(teachers.get(selected - 1));
        }
    }

    private void reviewClassGroupsWithoutTeacher(List<ClassGroup> groups) {
        printHeader("Class Groups Without a Teacher");
        for (int i = 0; i < groups.size(); i++) {
            ClassGroup group = groups.get(i);
            printOption("%d. %s - %s".formatted(i + 1, group.getCode(), group.getCourse().getName()));
        }
        int selected = promptForSelection("Select a class group:", groups.size());
        if (selected > 0) {
            assignTeacherToClassGroup(groups.get(selected - 1));
        }
    }

    private void reviewClassGroupsWithoutStudents(List<ClassGroup> groups) {
        printHeader("Class Groups Without Students");
        for (int i = 0; i < groups.size(); i++) {
            ClassGroup group = groups.get(i);
            printOption("%d. %s - %s".formatted(i + 1, group.getCode(), group.getCourse().getName()));
        }
        int selected = promptForSelection("Select a class group:", groups.size());
        if (selected > 0) {
            addMatchingStudentToClassGroup(groups.get(selected - 1));
        }
    }

    private void addStudentToMatchingClassGroup(Student student) {
        List<ClassGroup> groups = getClassGroupsForStudent(student);
        if (groups.isEmpty()) {
            printInfo("No class groups are available for this student's course.");
            waitForEnter();
            return;
        }
        printHeader("Class Groups for " + student.getCourse().getName());
        for (int i = 0; i < groups.size(); i++) {
            ClassGroup group = groups.get(i);
            printOption("%d. %s - %s".formatted(i + 1, group.getCode(), group.getCourse().getName()));
        }
        int selected = promptForSelection("Select a class group:", groups.size());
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
            printInfo("No unassigned students are available for this class group's course.");
            waitForEnter();
            return;
        }
        printHeader("Students for " + group.getCode());
        for (int i = 0; i < students.size(); i++) {
            Student student = students.get(i);
            printOption("%d. %s - %s (%s)".formatted(i + 1, student.getName(),
                    student.getCourse().getName(), student.getEnrollment()));
        }
        int selected = promptForSelection("Select a student to enroll:", students.size());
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
            printInfo("No class groups without a teacher are available.");
            waitForEnter();
            return;
        }
        printHeader("Class Groups Available for " + teacher.getName());
        for (int i = 0; i < groups.size(); i++) {
            ClassGroup group = groups.get(i);
            printOption("%d. %s - %s".formatted(i + 1, group.getCode(), group.getCourse().getName()));
        }
        int selected = promptForSelection("Select a class group:", groups.size());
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
            printInfo("No teachers are registered.");
            waitForEnter();
            return;
        }
        printHeader("Assign Teacher to " + group.getCode());
        for (int i = 0; i < teachers.size(); i++) {
            Teacher teacher = teachers.get(i);
            printOption("%d. %s (%s) - %s".formatted(
                    i + 1, teacher.getName(), teacher.getRegistration(), formatCourse(teacher.getSpecialty())));
        }
        int selected = promptForSelection("Select a teacher:", teachers.size());
        if (selected > 0) {
            printServiceResult(classGroupService.assignTeacherToClassGroup(
                    admin, teachers.get(selected - 1).getRegistration(), group.getCode()));
        }
    }

    protected void registerStudent() {
        printHeader("Register Student");
        printOption("Name:");
        String name = getStringInput();
        printOption("Username:");
        String username = getStringInput();
        printOption("Password:");
        String password = getStringInput();

        List<Course> courses = new ArrayList<>(
                reportService.getCourseRepository().getCourses().values());
        courses.sort(Comparator.comparing(Course::getName));
        if (courses.isEmpty()) {
            printError("Register a course before registering a student.");
            return;
        }
        for (int i = 0; i < courses.size(); i++) {
            printOption("%d. %s (%s)".formatted(i + 1, courses.get(i).getName(), courses.get(i).getCode()));
        }
        int courseIndex = promptForSelection("Select a course:", courses.size());
        if (courseIndex == 0) {
            return;
        }
        ServiceResult<Student> result = studentService.registerStudent(
                name, username, courses.get(courseIndex - 1), password);
        printServiceResult(result);
        if (result.getSuccess()) {
            printOption("Enroll now?");
            printOption("1. Yes");
            printOption("2. No");
            if (getIntegerInput() == 1) {
                addStudentToClassGroup(result.getData());
            }
        }
    }

    protected void addStudentToClassGroup() {
        List<Student> students = new ArrayList<>(
                reportService.getStudentRepository().getStudents().values());
        if (students.isEmpty()) {
            printError("No students registered.");
            return;
        }
        printHeader("Select Student");
        for (int i = 0; i < students.size(); i++) {
            printOption("%d. %s (%s)".formatted(i + 1, students.get(i).getName(), students.get(i).getEnrollment()));
        }
        int selected = promptForSelection("Select a student:", students.size());
        if (selected > 0) {
            addStudentToClassGroup(students.get(selected - 1));
        }
    }

    private void addStudentToClassGroup(Student student) {
        List<ClassGroup> groups = getClassGroupsForStudent(student);
        if (groups.isEmpty()) {
            printInfo("No class groups are available for this student's course.");
            waitForEnter();
            return;
        }
        printHeader("Class Groups for " + student.getCourse().getName());
        for (int i = 0; i < groups.size(); i++) {
            printOption("%d. %s - %s".formatted(i + 1, groups.get(i).getCode(),
                    groups.get(i).getCourse().getName()));
        }
        int selected = promptForSelection("Select a class group:", groups.size());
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
            printError("No students registered.");
            return;
        }
        for (int i = 0; i < students.size(); i++) {
            printOption("%d. %s (%s)".formatted(i + 1, students.get(i).getName(), students.get(i).getEnrollment()));
        }
        int selected = promptForSelection("Select a student:", students.size());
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
        printHeader("Register Teacher");
        printOption("Name:");
        String name = getStringInput();

        Course specialty = selectOrRegisterTeacherSpecialty();
        if (specialty == null) {
            return;
        }

        printOption("Registration:");
        String registration = getStringInput();
        printOption("Username:");
        String username = getStringInput();
        printOption("Password:");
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
        printHeader("Select Teacher Specialty");
        for (int i = 0; i < courses.size(); i++) {
            Course course = courses.get(i);
            printOption("%d. %s (%s)".formatted(i + 1, course.getName(), course.getCode()));
        }
        printOption("%d. Register a new course".formatted(courses.size() + 1));

        int selection = promptForSelection(
                "Select a specialty course or enter 0 to cancel:",
                courses.size() + 1);
        if (selection == 0) {
            printInfo("Teacher registration cancelled.");
            return null;
        }
        if (selection <= courses.size()) {
            return courses.get(selection - 1);
        }

        ServiceResult<Course> result = registerCourseAndReturn();
        if (!result.getSuccess()) {
            printError("Teacher registration cancelled because the course was not registered.");
            return null;
        }
        printInfo("New course selected as the teacher's specialty.");
        return result.getData();
    }

    private void offerClassGroupAssignment(Teacher teacher) {
        List<ClassGroup> groups = getClassGroupsWithoutTeacher().stream()
                .filter(group -> group.getCourse().getCode().equals(teacher.getSpecialty().getCode()))
                .toList();
        if (groups.isEmpty()) {
            printInfo("No unassigned class groups are available; the teacher has no assigned class groups.");
            waitForEnter();
            return;
        }
        printHeader("Assign Class Group");
        for (int i = 0; i < groups.size(); i++) {
            ClassGroup group = groups.get(i);
            printOption("%d. %s - %s".formatted(i + 1, group.getCode(), group.getCourse().getName()));
        }
        printOption("%d. No class group (leave unassigned)".formatted(groups.size() + 1));
        int selected = promptForSelection("Select a class group or leave the teacher unassigned:",
                groups.size() + 1);
        if (selected > 0 && selected <= groups.size()) {
            printServiceResult(classGroupService.assignTeacherToClassGroup(
                    admin, teacher.getRegistration(), groups.get(selected - 1).getCode()));
        } else {
            printInfo("Teacher registered without an assigned class group.");
            waitForEnter();
        }
    }

    protected void registerCourse() {
        registerCourseAndReturn();
    }

    private ServiceResult<Course> registerCourseAndReturn() {
        printHeader("Register Course");
        printOption("1. In-person");
        printOption("2. Online");
        int type = promptForSelection("Select course type:", 2);
        if (type == 0) {
            return new ServiceResult<>(false, "Course registration cancelled", null);
        }
        printOption("Name:");
        String name = getStringInput();
        printOption("Code:");
        String code = getStringInput();
        printOption("Study load:");
        int studyLoad = getIntegerInput();
        ServiceResult<Course> result;
        if (type == 1) {
            printOption("Classroom:");
            String classroom = getStringInput();
            result = courseService.registerInPersonCourse(name, code, studyLoad, classroom);
        } else {
            printOption("Platform:");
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
            printError("Register a course first.");
            return;
        }
        printHeader("Create Class Group");
        courses.sort(Comparator.comparing(Course::getName));
        for (int i = 0; i < courses.size(); i++) {
            Course course = courses.get(i);
            printOption("%d. %s (%s)".formatted(i + 1, course.getName(), course.getCode()));
        }
        int courseIndex = promptForSelection("Select a course:", courses.size());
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
        printOption("%d. No teacher (leave the class group unassigned)".formatted(teachers.size() + 1));
        int teacherIndex = promptForSelection("Select a teacher or leave the class group unassigned:",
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
            printError("No class groups registered.");
            return;
        }
        printHeader("Create Exam");
        for (int i = 0; i < groups.size(); i++) {
            printOption("%d. %s - %s".formatted(i + 1, groups.get(i).getCode(),
                    groups.get(i).getCourse().getName()));
        }
        int selected = promptForSelection("Select a class group:", groups.size());
        if (selected == 0) {
            return;
        }
        ClassGroup group = groups.get(selected - 1);
        if (group.getStudentList().isEmpty()) {
            printError("Cannot create an exam for a class with no students.");
            return;
        }
        printOption("Exam date (YYYY-MM-DD):");
        LocalDate date = getDateInput();
        printOption("Exam subject:");
        String subject = getStringInput();
        printServiceResult(classGroupService.createExam(
                admin, group.getCode(), date, subject));
    }

    protected void assignOrEditExamResult() {
        List<ClassGroup> groups = new ArrayList<>(
                reportService.getClassGroupRepository().getClassGroups().values());
        if (groups.isEmpty()) {
            printError("No class groups registered.");
            return;
        }
        for (int i = 0; i < groups.size(); i++) {
            printOption("%d. %s".formatted(i + 1, groups.get(i).getCode()));
        }
        int groupIndex = promptForSelection("Select a class group:", groups.size());
        if (groupIndex == 0) {
            return;
        }
        ClassGroup group = groups.get(groupIndex - 1);
        if (group.getExams().isEmpty()) {
            printError("No exams registered for this class group.");
            return;
        }
        for (int i = 0; i < group.getExams().size(); i++) {
            Exam exam = group.getExams().get(i);
            printOption("%d. %s - %s".formatted(i + 1, exam.getDate(), exam.getSubject()));
        }
        int examIndex = promptForSelection("Select an exam:", group.getExams().size());
        if (examIndex == 0) {
            return;
        }
        Exam exam = group.getExams().get(examIndex - 1);
        for (int i = 0; i < exam.getEvaluations().size(); i++) {
            Evaluation evaluation = exam.getEvaluations().get(i);
            printOption("%d. %s".formatted(i + 1, evaluation.getStudent().getName()));
        }
        int evaluationIndex = promptForSelection(
                "Select a student:", exam.getEvaluations().size());
        if (evaluationIndex == 0) {
            return;
        }
        Evaluation evaluation = exam.getEvaluations().get(evaluationIndex - 1);
        int attendanceOption = promptForSelection(
                "1. Present  2. Absent  0. Cancel", 2);
        if (attendanceOption == 0) {
            return;
        }
        boolean attendance = attendanceOption == 1;
        Double grade = null;
        if (attendance) {
            while (true) {
                printOption("Grade (0 to 10):");
                try {
                    grade = Double.parseDouble(getStringInput());
                    if (Double.isFinite(grade) && grade >= 0 && grade <= 10) {
                        break;
                    }
                } catch (NumberFormatException ignored) {
                    // Prompt again.
                }
                printError("Grade must be a number from 0 to 10.");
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
        printHeader("Reports");
        printOption("1. Courses");
        printOption("2. Students");
        printOption("3. Teachers");
        printOption("4. Class Groups");
        printOption("5. Exams");
        int option = getIntegerInput();
        switch (option) {
            case 1 -> viewCourses();
            case 2 -> viewStudents();
            case 3 -> viewTeachers();
            case 4 -> viewClassGroups();
            case 5 -> viewAllExams();
            default -> printError("Invalid option. Try again.");
        }
    }

    private void viewAllExams() {
        List<ClassGroup> groups = new ArrayList<>(
                reportService.getClassGroupRepository().getClassGroups().values());
        printHeader("Registered Exams");
        if (groups.isEmpty()) {
            printInfo("No class groups registered.");
        } else {
            for (ClassGroup group : groups) {
                printInfo("Class " + group.getCode() + ":");
                if (group.getExams().isEmpty()) {
                    printInfo("  No exams.");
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
            printError("Enter a number from 0 to %d.".formatted(itemCount));
        }
    }

    private String formatCourse(Course course) {
        if (course == null) {
            return "Not assigned";
        }
        return course.getName() + " (" + course.getCode() + ")";
    }

    private void waitForEnter() {
        printOption("Press Enter to continue.");
        getStringInput();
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
