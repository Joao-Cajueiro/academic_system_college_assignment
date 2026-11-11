package service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import model.*;
import repository.*;

public class ClassGroupService {

    public ServiceResult<Void> registerClassGroup(
            User user,
            ClassGroupRepository classGroupRepository,
            TeacherRepository teacherRepository,
            CourseRepository courseRepository,
            String teacherRegistration, String courseCode) {

        if (!isUserAuthorized(user, List.of(Role.ADMIN))) {
            return new ServiceResult<>(false, "Unauthorized User", null);
        }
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
            User user,
            StudentRepository studentRepository,
            ClassGroupRepository classGroupRepository,
            int studentEnrollment,
            String classGroupCode) {

        if (!isUserAuthorized(user, List.of(Role.ADMIN))) {
            return new ServiceResult<>(false, "Unauthorized User", null);
        }
        try {
            Student student = studentRepository.getStudentByEnrollment(studentEnrollment);
            ClassGroup classGroup = classGroupRepository.getClassGroupByCode(classGroupCode);
            if (isStudentEnrolled(classGroup, studentEnrollment)) {
                return new ServiceResult<>(false, "Student is already enrolled in this class", null);
            }
            if (classGroupRepository.getClassGroupCodeForStudent(studentEnrollment).isPresent()) {
                return new ServiceResult<>(false, "Student is already enrolled in another class", null);
            }
            classGroup.addStudent(student);
            return new ServiceResult<>(true, "Student added to class successfully", null);
        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
    }

    public ServiceResult<Void> removeStudent(
            User user,
            StudentRepository studentRepository,
            ClassGroupRepository classGroupRepository,
            int studentEnrollment,
            String classGroupCode) {
        if (!isUserAuthorized(user, List.of(Role.ADMIN))) {
            return new ServiceResult<>(false, "Unauthorized User", null);
        }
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
            User user,
            ClassGroupRepository classGroupRepository,
            String classGroupCode,
            Evaluation evaluation) {

        if (!isUserAuthorized(user, List.of(Role.ADMIN, Role.TEACHER))) {
            return new ServiceResult<>(false, "Unauthorized User", null);
        }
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
            User user,
            ClassGroupRepository classGroupRepository,
            String classGroupCode,
            Optional<Integer> studentEnrollment) {

        if (!isUserAuthorized(user, List.of(Role.ADMIN, Role.TEACHER))) {
            return new ServiceResult<>(false, "Unauthorized User", null);
        }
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

    public ServiceResult<String> getClassGroupCodeForStudent(
            User requester,
            StudentRepository studentRepository,
            ClassGroupRepository classGroupRepository,
            int studentEnrollment) {

        if (!isUserAuthorized(requester, List.of(Role.ADMIN, Role.TEACHER, Role.STUDENT))) {
            return new ServiceResult<>(false, "Unauthorized User", null);
        }
        if (studentRepository == null || classGroupRepository == null) {
            return new ServiceResult<>(false, "Student and class group repositories are required", null);
        }

        boolean isAdmin = requester.getRole() == Role.ADMIN;
        boolean isStudentViewingSelf = requester.getRole() == Role.STUDENT
                && requester instanceof Student
                && ((Student) requester).getEnrollment() == studentEnrollment;
        boolean isTeacher = requester.getRole() == Role.TEACHER && requester instanceof Teacher;

        if (!isAdmin && !isStudentViewingSelf && !isTeacher) {
            return new ServiceResult<>(false, "Unauthorized User", null);
        }

        try {
            studentRepository.getStudentByEnrollment(studentEnrollment);
            Optional<String> classGroupCode = classGroupRepository.getClassGroupCodeForStudent(studentEnrollment);
            if (classGroupCode.isEmpty()) {
                return new ServiceResult<>(false, "Student is not enrolled in a class group", null);
            }

            if (isTeacher) {
                ClassGroup classGroup = classGroupRepository.getClassGroupByCode(classGroupCode.get());
                if (classGroup.getTeacher() == null
                        || !Objects.equals(classGroup.getTeacher().getRegistration(),
                                ((Teacher) requester).getRegistration())) {
                    return new ServiceResult<>(false, "Unauthorized User", null);
                }
            }

            return new ServiceResult<>(true, "Student class group fetched successfully", classGroupCode.get());
        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
    }

    public ServiceResult<List<Evaluation>> getEvaluationsForStudent(
            User requester,
            StudentRepository studentRepository,
            ClassGroupRepository classGroupRepository,
            int studentEnrollment) {
        ServiceResult<String> classGroupCodeResult = getClassGroupCodeForStudent(
                requester, studentRepository, classGroupRepository, studentEnrollment);
        if (!classGroupCodeResult.getSuccess()) {
            return new ServiceResult<>(false, classGroupCodeResult.getMessage(), null);
        }

        try {
            ClassGroup classGroup = classGroupRepository.getClassGroupByCode(classGroupCodeResult.getData());
            List<Evaluation> evaluations = classGroup.getStudentEvaluations().stream()
                    .filter(evaluation -> evaluation.getStudent() != null
                            && evaluation.getStudent().getEnrollment() == studentEnrollment)
                    .collect(Collectors.toList());
            return new ServiceResult<>(true, "Student evaluations fetched successfully", evaluations);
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

    private boolean isUserAuthorized(User user, List<Role> authorizedRoles) {
        return user != null && user.getRole() != null && authorizedRoles.contains(user.getRole());
    }
}
