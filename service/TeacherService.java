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
            return new ServiceResult<>(false, "Teacher specialty course is required", null);
        }
        if (this.teacherRepository.hasTeacherRegistration(registration)) {
            return new ServiceResult<>(false, "Teacher registration already exists", null);
        }

        Teacher teacher = new Teacher(name, specialty, registration, username, password);
        try {
            this.teacherRepository.addTeacher(teacher);
            return new ServiceResult<>(true, "Teacher registered successfully", teacher);
        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
    }

    public ServiceResult<Teacher> getTeacher(String registration) {
        try {
            Teacher teacher = this.teacherRepository.getTeacherByRegistration(registration);
            return new ServiceResult<>(true, "Teacher found successfully", teacher);
        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
    }
}
