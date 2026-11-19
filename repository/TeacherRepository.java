package repository;

import java.util.HashMap;
import java.util.Map;

import model.Teacher;

public class TeacherRepository {
    private final Map<String, Teacher> teachers = new HashMap<>();

    public void addTeacher(Teacher teacher) {
        if (teachers.containsKey(teacher.getRegistration())) {
            throw new IllegalArgumentException("O registro do professor já existe.");
        } else {
            teachers.put(teacher.getRegistration(), teacher);
        }
    }

    public Teacher getTeacherByRegistration(String registration) {
        if (!teachers.containsKey(registration)) {
            throw new IllegalArgumentException("O registro do professor não foi encontrado.");
        } else {
            return teachers.get(registration);
        }
    }

    public boolean hasTeacherRegistration(String registration) {
        return teachers.containsKey(registration);
    }

    public Map<String, Teacher> getTeachers() {
        return Map.copyOf(this.teachers);
    }
}
