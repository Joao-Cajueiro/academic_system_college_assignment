package repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import model.ClassGroup;

public class ClassGroupRepository {
    private final Map<String, ClassGroup> classGroups = new HashMap<>();

    public void addClassGroup(ClassGroup classGroup) {
        if (classGroups.containsKey(classGroup.getCode())) {
            throw new IllegalArgumentException("Class code already exists");
        } else {
            classGroups.put(classGroup.getCode(), classGroup);
        }
    }

    public ClassGroup getClassGroupByCode(String code) {
        if (!classGroups.containsKey(code)) {
            throw new IllegalArgumentException("Class code was not found");
        } else {
            return classGroups.get(code);
        }
    }

    public Map<String, ClassGroup> getClassGroups() {
        return Map.copyOf(classGroups);
    }

    public Optional<String> getClassGroupCodeForStudent(String enrollment) {
        return classGroups.values().stream()
                .filter(classGroup -> classGroup.getStudentList().stream()
                        .anyMatch(student -> student.getEnrollment().equals(enrollment)))
                .map(ClassGroup::getCode)
                .findFirst();
    }
}
