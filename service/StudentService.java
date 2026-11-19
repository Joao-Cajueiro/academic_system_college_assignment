package service;

import java.time.LocalDate;
import model.*;
import repository.StudentRepository;

public class StudentService {
    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    private String generateEnrollment() {
        int yearPrefix = LocalDate.now().getYear() * 1000;
        return String.valueOf(this.studentRepository.getStudentQuantity() + 1 + yearPrefix);
    }

    public ServiceResult<Student> registerStudent(String name,
            String username,
            Course course,
            String password) {
        String enrollment = generateEnrollment();
        Student student = new Student(name, enrollment, course, username, password);
        try {
            this.studentRepository.addStudent(student);
            return new ServiceResult<>(true, "Aluno cadastrado com sucesso.", student);
        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
    }

    public ServiceResult<Student> getStudent(String enrollment) {
        try {
            Student student = this.studentRepository.getStudentByEnrollment(enrollment);
            return new ServiceResult<>(true, "Aluno encontrado com sucesso.", student);
        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
    }
}
