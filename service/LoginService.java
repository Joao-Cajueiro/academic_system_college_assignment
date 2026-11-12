package service;

import model.Student;
import model.Teacher;
import model.User;

public class LoginService {
    private final StudentService studentService;
    private final TeacherService teacherService;
    private final String adminUsername = "admin";
    private final String adminPassword = "s3cr3t_p4ssw0rd";

    public LoginService(StudentService studentService, TeacherService teacherService) {
        this.studentService = studentService;
        this.teacherService = teacherService;
    }

    public ServiceResult<User> login(String identification, String password) {
        ServiceResult<Student> studentQuery = studentService.getStudent(identification);
        if (studentQuery.getSuccess()) {
            Student student = studentQuery.getData();
            if (student != null && java.util.Objects.equals(student.getPassword(), password)) {
                return new ServiceResult<>(true, "Successfully logged in.", student);
            }
            return new ServiceResult<>(false, "Wrong password.", null);
        }

        ServiceResult<Teacher> teacherQuery = teacherService.getTeacher(identification);
        if (teacherQuery.getSuccess()) {
            Teacher teacher = teacherQuery.getData();
            if (teacher != null && java.util.Objects.equals(teacher.getPassword(), password)) {
                return new ServiceResult<>(true, "Successfully logged in.", teacher);
            }
            return new ServiceResult<>(false, "Wrong password.", null);
        }

        return new ServiceResult<>(false, "Couldn't find user with this identification.", null);
    }
}
