import java.time.LocalDate;

import model.Admin;
import model.Role;
import repository.*;
import service.*;

public class Seed {
        public static void seedRepository(
                        ClassGroupRepository classGroupRepository,
                        CourseRepository courseRepository,
                        StudentRepository studentRepository,
                        TeacherRepository teacherRepository) {
                CourseService courseService = new CourseService(courseRepository);
                StudentService studentService = new StudentService(studentRepository);
                TeacherService teacherService = new TeacherService(teacherRepository);
                ClassGroupService classGroupService = new ClassGroupService(
                                classGroupRepository,
                                studentRepository,
                                teacherRepository,
                                courseRepository);

                courseService.registerInPersonCourse("Análise e Desenvolvimento de Sistemas", "ADS", 2200, "2A");
                courseService.registerInPersonCourse("Ciência da Computação", "CS", 3000, "3B");
                courseService.registerOnlineCourse("Ciência de Dados", "DS", 1800, "Moodle");
                courseService.registerOnlineCourse("Cibersegurança", "CYB", 1600, "Canvas");
                courseService.registerInPersonCourse("Inteligência Artificial", "AI", 2000, "4C");

                teacherService.registerTeacher(
                                "Alan Turing", courseService.getCourse("ADS").getData(), "2015-CS-AT", "alan_turing",
                                "teacher1");
                teacherService.registerTeacher(
                                "Grace Hopper", courseService.getCourse("ADS").getData(), "2016-CS-GH", "grace_hopper",
                                "teacher2");
                teacherService.registerTeacher(
                                "Ada Lovelace", courseService.getCourse("CS").getData(), "2017-CS-AL", "ada_lovelace",
                                "teacher3");
                teacherService.registerTeacher(
                                "Dennis Ritchie", courseService.getCourse("CS").getData(), "2018-CS-DR",
                                "dennis_ritchie", "teacher4");
                teacherService.registerTeacher(
                                "Katherine Johnson", courseService.getCourse("DS").getData(), "2019-DS-KJ",
                                "katherine_johnson",
                                "teacher5");
                teacherService.registerTeacher(
                                "Linus Torvalds", courseService.getCourse("CYB").getData(), "2020-CYB-LT",
                                "linus_torvalds",
                                "teacher6");
                teacherService.registerTeacher(
                                "Aristotle", courseService.getCourse("AI").getData(), "2021-AI-AR", "aristotle",
                                "teacher7");

                String[][] initialStudents = {
                                { "João Victor", "ADS", "0" },
                                { "Albert Einstein", "ADS", "0" },
                                { "Marie Curie", "ADS", "1" },
                                { "Isaac Newton", "ADS", "1" },
                                { "Galileo Galilei", "ADS", "2" },
                                { "Nikola Tesla", "ADS", "2" },
                                { "Charles Darwin", "CS", "3" },
                                { "Rosalind Franklin", "CS", "3" },
                                { "Niels Bohr", "CS", "4" },
                                { "Emmy Noether", "CS", "4" },
                                { "Srinivasa Ramanujan", "CS", "5" },
                                { "Alan Kay", "CS", "5" },
                                { "Carl Sagan", "DS", "6" },
                                { "Jane Goodall", "DS", "6" },
                                { "Richard Feynman", "DS", "7" },
                                { "Lise Meitner", "DS", "7" },
                                { "Socrates", "CYB", "8" },
                                { "Plato", "CYB", "9" },
                                { "Immanuel Kant", "AI", "10" },
                                { "Hypatia", "AI", "11" },
                                { "Euclid", "ADS", null },
                                { "Archimedes", "CS", null },
                                { "Bertrand Russell", "DS", null },
                                { "Hannah Arendt", "AI", null }
                };

                String[] classGroupCourses = {
                                "ADS", "ADS", "ADS", "CS", "CS", "CS",
                                "DS", "DS", "CYB", "CYB", "AI", "AI"
                };
                String[] classGroupTeachers = {
                                "2015-CS-AT", "2016-CS-GH", null, "2017-CS-AL", "2018-CS-DR", null,
                                "2019-DS-KJ", null, null, null, null, null
                };
                String[] classGroupCodes = new String[classGroupCourses.length];
                for (int i = 0; i < classGroupCourses.length; i++) {
                        classGroupCodes[i] = classGroupService.registerClassGroup(
                                        new Admin("admin", Role.ADMIN, "admin1"),
                                        classGroupTeachers[i],
                                        classGroupCourses[i]).getData().getCode();
                }

                registerStudents(studentService, courseService, classGroupService, classGroupCodes, initialStudents, 1);

                for (String classGroupCode : classGroupCodes) {
                        createExam(classGroupService, classGroupCode, "Fundamentos e Conceitos");
                }

                String[][] additionalStudents = {
                                { "Tim Berners-Lee", "CYB", "8" },
                                { "Margaret Hamilton", "CYB", "9" },
                                { "Barbara Liskov", "AI", "10" },
                                { "Donald Knuth", "AI", "11" },
                                { "Friedrich Nietzsche", "ADS", null },
                                { "Simone de Beauvoir", "CS", null }
                };
                registerStudents(studentService, courseService, classGroupService, classGroupCodes, additionalStudents,
                                25);

                for (String classGroupCode : classGroupCodes) {
                        createExam(classGroupService, classGroupCode, "Aplicações e Estudos de Caso");
                }
        }

        private static void registerStudents(
                        StudentService studentService,
                        CourseService courseService,
                        ClassGroupService classGroupService,
                        String[] classGroupCodes,
                        String[][] students,
                        int firstStudentNumber) {
                for (int i = 0; i < students.length; i++) {
                        int studentNumber = firstStudentNumber + i;
                        String enrollment = registerStudent(studentService, courseService, students[i], studentNumber);
                        if (students[i][2] != null) {
                                classGroupService.addStudent(
                                                new Admin("admin", Role.ADMIN, "admin1"),
                                                enrollment,
                                                classGroupCodes[Integer.parseInt(students[i][2])]);
                        }
                }
        }

        private static String registerStudent(
                        StudentService studentService,
                        CourseService courseService,
                        String[] student,
                        int studentNumber) {
                return studentService.registerStudent(
                                student[0],
                                studentNumber == 1 ? "joaovictorcajueiro" : "student" + studentNumber,
                                courseService.getCourse(student[1]).getData(),
                                "student" + studentNumber).getData().getEnrollment();
        }

        private static void createExam(ClassGroupService classGroupService, String classGroupCode, String subject) {
                classGroupService.createExam(
                                new Admin("admin", Role.ADMIN, "admin1"),
                                classGroupCode,
                                LocalDate.now(),
                                subject);
        }
}
