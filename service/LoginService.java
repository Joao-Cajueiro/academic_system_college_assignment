package service;

import java.util.Objects;

import model.Admin;
import model.Student;
import model.Teacher;
import model.User;

public class LoginService {
    private final StudentService studentService;
    private final TeacherService teacherService;
    private final Admin admin;

    public LoginService(StudentService studentService, TeacherService teacherService, Admin admin) {
        this.studentService = studentService;
        this.teacherService = teacherService;
        this.admin = admin;
    }

    public ServiceResult<User> login(String identification, String password) {
        if (Objects.equals(admin.getUsername(), identification)) {
            if (admin.authenticate(password)) {
                return new ServiceResult<>(true, "Login realizado com sucesso.", admin);
            }
            return new ServiceResult<>(false, "Senha incorreta.", null);
        }

        ServiceResult<Student> studentQuery = studentService.getStudent(identification);
        if (studentQuery.getSuccess()) {
            Student student = studentQuery.getData();
            if (student != null && student.authenticate(password)) {
                return new ServiceResult<>(true, "Login realizado com sucesso.", student);
            }
            return new ServiceResult<>(false, "Senha incorreta.", null);
        }

        ServiceResult<Teacher> teacherQuery = teacherService.getTeacher(identification);
        if (teacherQuery.getSuccess()) {
            Teacher teacher = teacherQuery.getData();
            if (teacher != null && teacher.authenticate(password)) {
                return new ServiceResult<>(true, "Login realizado com sucesso.", teacher);
            }
            return new ServiceResult<>(false, "Senha incorreta.", null);
        }

        return new ServiceResult<>(false, "Não foi possível encontrar um usuário com esta identificação.", null);
    }
}
