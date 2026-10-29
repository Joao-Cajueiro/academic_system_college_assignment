package service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import model.*;
import repository.*;

public class ClassGroupService {

    public ServiceResult<Void> registerClassGroup(
            ClassGroupRepository classGroupRepository,
            TeacherRepository teacherRepository,
            CourseRepository courseRepository,
            String teacherRegistration, String courseCode) {
        try {
            Teacher teacher = teacherRepository.getTeacherByRegistration(teacherRegistration);
            Course course = courseRepository.getCourseByCode(courseCode);
            String classGroupCode = generateClassGroupCode(classGroupRepository, courseCode);
            ClassGroup classGroup = new ClassGroup(classGroupCode, teacher, course);
            classGroupRepository.addClassGroup(classGroup);

            return new ServiceResult<>(true, "Class Group registered successfully.", null);

        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
    }

    public ServiceResult<Void> addStudent(
            StudentRepository studentRepository,
            ClassGroupRepository classGroupRepository,
            int studentEnrollment,
            String classGroupCode) {
        try {
            Student student = studentRepository.getStudentByEnrollment(studentEnrollment);
            ClassGroup classGroup = classGroupRepository.getClassGroupByCode(classGroupCode);
            if (isStudentEnrolled(classGroup, studentEnrollment)) {
                return new ServiceResult<>(false, "Student is already enrolled in this class", null);
            }
            classGroup.addStudent(student);
            return new ServiceResult<>(true, "Student added to class successfully", null);
        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
    }

    public ServiceResult<Void> removeStudent(
            StudentRepository studentRepository,
            ClassGroupRepository classGroupRepository,
            int studentEnrollment,
            String classGroupCode) {
        try {
            Student student = studentRepository.getStudentByEnrollment(studentEnrollment);
            ClassGroup classGroup = classGroupRepository.getClassGroupByCode(classGroupCode);
            if (!isStudentEnrolled(classGroup, studentEnrollment)) {
                return new ServiceResult<>(false, "Student is not enrolled in this class", null);
            }
            classGroup.removeStudent(student);
            return new ServiceResult<>(true, "Student removed from class successfully", null);
        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
    }

    public ServiceResult<Void> addEvaluation(
            ClassGroupRepository classGroupRepository,
            String classGroupCode,
            Evaluation evaluation) {
        if (evaluation == null || evaluation.getStudent() == null) {
            return new ServiceResult<>(false, "Evaluation and its student are required", null);
        }

        try {
            ClassGroup classGroup = classGroupRepository.getClassGroupByCode(classGroupCode);
            if (!isStudentEnrolled(classGroup, evaluation.getStudent().getEnrollment())) {
                return new ServiceResult<>(false, "Evaluation student is not enrolled in this class", null);
            }
            classGroup.addEvaluation(evaluation);
            return new ServiceResult<>(true, "Evaluation added successfully", null);
        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
    }

    public ServiceResult<ArrayList<Evaluation>> getStudentEvaluations(
            ClassGroupRepository classGroupRepository,
            String classGroupCode,
            Optional<Integer> studentEnrollment) {
        if (studentEnrollment == null) {
            return new ServiceResult<>(false, "Student enrollment filter cannot be null", null);
        }

        try {
            ClassGroup classGroup = classGroupRepository.getClassGroupByCode(classGroupCode);
            ArrayList<Evaluation> evaluations = classGroup.getStudentEvaluations();

            if (studentEnrollment.isPresent()) {
                Stream<Evaluation> studentEvaluationStream = evaluations.stream()
                        .filter(evaluation -> evaluation.getStudent().getEnrollment() == studentEnrollment.get());

                ArrayList<Evaluation> studentEvaluations = studentEvaluationStream
                        .collect(Collectors.toCollection(ArrayList::new));
                return new ServiceResult<>(
                        true,
                        "Student evaluations fetched successfully",
                        studentEvaluations);
            } else {
                return new ServiceResult<>(
                        true,
                        "Student evaluations fetched successfully",
                        evaluations);
            }
        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
    }

    private String generateClassGroupCode(ClassGroupRepository db, String courseCode) {
        Map<String, ClassGroup> classGroups = db.getClassGroups();
        long courseCount = classGroups.values().stream()
                .filter(group -> group.getCourse().getCode().equals(courseCode)).count();
        int count = (int) (courseCount);
        int yearSufix = LocalDate.now().getYear();
        String classGroupCode = courseCode + (count + 1) + yearSufix;

        return classGroupCode;

    }

    private boolean isStudentEnrolled(ClassGroup classGroup, int studentEnrollment) {
        return classGroup.getStudentList().stream()
                .anyMatch(student -> student.getEnrollment() == studentEnrollment);
    }
}
