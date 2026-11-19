package service;

import model.Teacher;
import model.Course;
import repository.TeacherRepository;

public class TeacherService {
    private final TeacherRepository teacherRepository;

    public TeacherService(TeacherRepository teacherRepository) {
        this.teacherRepository = teacherRepository;
    }

    public ServiceResult<Teacher> registerTeacher(String name,
            Course specialty,
            String registration,
            String username,
            String password) {
        if (specialty == null) {
            return new ServiceResult<>(false, "O curso de especialidade do professor é obrigatório.", null);
        }
        if (this.teacherRepository.hasTeacherRegistration(registration)) {
            return new ServiceResult<>(false, "O registro do professor já existe.", null);
        }

        Teacher teacher = new Teacher(name, specialty, registration, username, password);
        try {
            this.teacherRepository.addTeacher(teacher);
            return new ServiceResult<>(true, "Professor cadastrado com sucesso.", teacher);
        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
    }

    public ServiceResult<Teacher> getTeacher(String registration) {
        try {
            Teacher teacher = this.teacherRepository.getTeacherByRegistration(registration);
            return new ServiceResult<>(true, "Professor encontrado com sucesso.", teacher);
        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
    }
}
