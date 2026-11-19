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
                ReportService reportService = new ReportService(
                                courseRepository,
                                studentRepository,
                                teacherRepository,
                                classGroupRepository);
                Admin admin = new Admin("admin", Role.ADMIN, "admin1");
                LoginService loginService = new LoginService(
                                studentService,
                                teacherService,
                                admin);

                Seed.seedRepository(
                                classGroupRepository,
                                courseRepository,
                                studentRepository,
                                teacherRepository);
                UI ui = new UI(
                                reportService,
                                classGroupService,
                                loginService,
                                studentService,
                                teacherService,
                                courseService,
                                evaluationService);
                ui.run();
        }
}
