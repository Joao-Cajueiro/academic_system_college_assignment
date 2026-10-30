package service;

import java.time.LocalDate;
import model.*;
import repository.StudentRepository;

public class StudentService {

    private int generateEnrollment(StudentRepository studentRepository) {
        int yearPrefix = LocalDate.now().getYear() * 1000;
        return studentRepository.getStudentQuantity() + 1 + yearPrefix;
    }

    public ServiceResult<Void> registerStudent(StudentRepository studentRepository,
            String name,
            String username,
            Course course,
            String password) {
        int enrollment = generateEnrollment(studentRepository);
        Student student = new Student(name, enrollment, course, username, password);
        try {
            studentRepository.addStudent(student);
            return new ServiceResult<>(true, "Student registered successfully", null);
        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
    }

    public static ServiceResult<Student> getStudent(StudentRepository studentRepository, int enrollment) {
        try {
            Student student = studentRepository.getStudentByEnrollment(enrollment);
            return new ServiceResult<>(true, "Student found successfully", student);
        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
    }
}
