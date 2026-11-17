import java.time.LocalDate;

import model.*;
import repository.*;
import service.*;
import ui.*;

public class Main {
        public static void main(String[] args) {
                CourseRepository courseRepository = new CourseRepository();
                StudentRepository studentRepository = new StudentRepository();
                TeacherRepository teacherRepository = new TeacherRepository();
                ClassGroupRepository classGroupRepository = new ClassGroupRepository();

                EvaluationService evaluationService = new EvaluationService(classGroupRepository);
                CourseService courseService = new CourseService(courseRepository);
                StudentService studentService = new StudentService(studentRepository);
                TeacherService teacherService = new TeacherService(teacherRepository);
                ClassGroupService classGroupService = new ClassGroupService(
                                classGroupRepository,
                                studentRepository,
                                teacherRepository,
                                courseRepository);

                Course ads = requireData(courseService.registerInPersonCourse(
                                "Análise e Desenvolvimento de Sistemas",
                                "ADS",
                                2200,
                                "2A"));
                Student student = requireData(studentService.registerStudent(
                                "João Victor",
                                "joaovictorcajueiro",
                                ads,
                                "student1"));
                Teacher teacher = requireData(teacherService.registerTeacher(
                                "Alan Turing",
                                "Computer Science",
                                "2015-CS-AT",
                                "alan_turing",
                                "teacher1"));

                Admin admin = new Admin("admin", Role.ADMIN, "admin1");
                ClassGroup adsClass = requireData(
                                classGroupService.registerClassGroup(admin, teacher.getRegistration(), ads.getCode()));

                classGroupService.addStudent(admin, student.getEnrollment(), adsClass.getCode());
                int programmingExamCode = requireData(classGroupService.createExam(
                                admin, adsClass.getCode(), LocalDate.now(), "Programming Fundamentals"));
                Exam programmingExam = requireData(classGroupService.getExamByCode(
                                admin, adsClass.getCode(), programmingExamCode));
                Evaluation programmingEvaluation = programmingExam.getEvaluations().getFirst();
                requireData(evaluationService.assignEvaluationResult(
                                admin, adsClass.getCode(), programmingExamCode, programmingEvaluation, true, 9.8));

                int dataStructuresExamCode = requireData(classGroupService.createExam(
                                admin, adsClass.getCode(), LocalDate.now(), "Data Structures"));
                Exam dataStructuresExam = requireData(classGroupService.getExamByCode(
                                admin, adsClass.getCode(), dataStructuresExamCode));
                Evaluation dataStructuresEvaluation = dataStructuresExam.getEvaluations().getFirst();
                requireData(evaluationService.assignEvaluationResult(
                                admin, adsClass.getCode(), dataStructuresExamCode, dataStructuresEvaluation, true, 8.7));

                ReportService reportService = new ReportService(
                                courseRepository,
                                studentRepository,
                                teacherRepository,
                                classGroupRepository);
                LoginService loginService = new LoginService(studentService, teacherService, admin);
                UI ui = new UI(reportService, classGroupService, loginService, evaluationService);

                ui.run();
        }

        private static <T> T requireData(ServiceResult<T> result) {
                if (!result.getSuccess()) {
                        throw new IllegalStateException(result.getMessage());
                }
                return result.getData();
        }
}
