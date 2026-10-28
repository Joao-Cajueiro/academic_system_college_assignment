package repository;

import java.util.HashMap;
import java.util.Map;

import model.*;

public class StudentRepository {
    private final Map<Integer, Student> students = new HashMap<>();

    public void addStudent(Student student) {
        if (students.containsKey(student.getEnrollment())) {
            throw new IllegalArgumentException("Enrollment Already exists");
        } else {
            students.put(student.getEnrollment(), student);
        }
    }

    public Student getStudentByEnrollment(int enrollment) {
        if (!students.containsKey(enrollment)) {
            throw new IllegalArgumentException("Enrollment was not found");
        } else {
            return students.get(enrollment);
        }
    }

    public int getStudentQuantity() {
        return this.students.size();
    }
}
