package service;

import model.Teacher;
import repository.TeacherRepository;

public class TeacherService {
    public ServiceResult<Void> registerTeacher(TeacherRepository teacherRepository,
            String name,
            String specialty,
            String registration,
            String username,
            String password) {
        if (teacherRepository.hasTeacherRegistration(registration)) {
            return new ServiceResult<>(false, "Teacher registration already exists", null);
        }

        Teacher teacher = new Teacher(name, specialty, registration, username, password);
        try {
            teacherRepository.addTeacher(teacher);
            return new ServiceResult<>(true, "Teacher registered successfully", null);
        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
    }

    public ServiceResult<Teacher> getTeacher(TeacherRepository teacherRepository, String registration) {
        try {
            Teacher teacher = teacherRepository.getTeacherByRegistration(registration);
            return new ServiceResult<>(true, "Teacher found successfully", teacher);
        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
    }
}
