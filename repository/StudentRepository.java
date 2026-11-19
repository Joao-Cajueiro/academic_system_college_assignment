package repository;

import java.util.HashMap;
import java.util.Map;

import model.*;

public class StudentRepository {
    private final Map<String, Student> students = new HashMap<>();

    public void addStudent(Student student) {
        if (students.containsKey(student.getEnrollment())) {
            throw new IllegalArgumentException("A matrícula já existe.");
        } else {
            students.put(student.getEnrollment(), student);
        }
    }

    public Student getStudentByEnrollment(String enrollment) {
        if (!students.containsKey(enrollment)) {
            throw new IllegalArgumentException("A matrícula não foi encontrada.");
        } else {
            return students.get(enrollment);
        }
    }

    public int getStudentQuantity() {
        return this.students.size();
    }

    public Map<String, Student> getStudents() {
        return Map.copyOf(this.students);
    }
}
