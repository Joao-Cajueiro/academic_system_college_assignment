package service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import model.*;
import repository.*;

public class ClassGroupService {
    private final ClassGroupRepository classGroupRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final CourseRepository courseRepository;

    public ClassGroupService(
            ClassGroupRepository classGroupRepository,
            StudentRepository studentRepository,
            TeacherRepository teacherRepository,
            CourseRepository courseRepository) {
        this.classGroupRepository = classGroupRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.courseRepository = courseRepository;
    }

    public ServiceResult<ClassGroup> registerClassGroup(User requester,
            String teacherRegistration, String courseCode) {

        if (!isUserAuthorized(requester, List.of(Role.ADMIN))) {
            return new ServiceResult<>(false, "Usuário não autorizado.", null);
        }
        try {
            Teacher teacher = teacherRegistration == null || teacherRegistration.isBlank()
                    ? null
                    : this.teacherRepository.getTeacherByRegistration(teacherRegistration);
            Course course = this.courseRepository.getCourseByCode(courseCode);
            String classGroupCode = generateClassGroupCode(courseCode);
            ClassGroup classGroup = new ClassGroup(classGroupCode, teacher, course);
            this.classGroupRepository.addClassGroup(classGroup);

            return new ServiceResult<>(true, "Turma cadastrada com sucesso.", classGroup);

        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
    }

    public ServiceResult<Void> assignTeacherToClassGroup(
            User requester,
            String teacherRegistration,
            String classGroupCode) {
        if (!isUserAuthorized(requester, List.of(Role.ADMIN))) {
            return new ServiceResult<>(false, "Usuário não autorizado.", null);
        }
        try {
            Teacher teacher = this.teacherRepository.getTeacherByRegistration(teacherRegistration);
            ClassGroup classGroup = this.classGroupRepository.getClassGroupByCode(classGroupCode);
            if (classGroup.getTeacher() != null) {
                return new ServiceResult<>(false, "A turma já possui um professor atribuído.", null);
            }
            if (teacher.getSpecialty() == null
                    || classGroup.getCourse() == null
                    || !teacher.getSpecialty().getCode().equals(classGroup.getCourse().getCode())) {
                return new ServiceResult<>(false,
                        "A especialidade do professor deve corresponder ao curso da turma.", null);
            }
            classGroup.setTeacher(teacher);
            return new ServiceResult<>(true, "Professor atribuído à turma com sucesso.", null);
        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
    }

    public ServiceResult<Void> addStudent(
            User requester,
            String studentEnrollment,
            String classGroupCode) {

        if (!isUserAuthorized(requester, List.of(Role.ADMIN))) {
            return new ServiceResult<>(false, "Usuário não autorizado.", null);
        }
        try {
            Student student = this.studentRepository.getStudentByEnrollment(studentEnrollment);
            ClassGroup classGroup = this.classGroupRepository.getClassGroupByCode(classGroupCode);
            if (student.getCourse() == null
                    || classGroup.getCourse() == null
                    || !Objects.equals(student.getCourse().getCode(), classGroup.getCourse().getCode())) {
                return new ServiceResult<>(false,
                        "O curso do aluno deve corresponder ao curso da turma.", null);
            }
            if (isStudentEnrolled(classGroup, studentEnrollment)) {
                return new ServiceResult<>(false, "O aluno já está matriculado nesta turma.", null);
            }
            if (this.classGroupRepository.getClassGroupCodeForStudent(studentEnrollment).isPresent()) {
                return new ServiceResult<>(false, "O aluno já está matriculado em outra turma.", null);
            }
            classGroup.addStudent(student);
            return new ServiceResult<>(true, "Aluno matriculado na turma com sucesso.", null);
        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
    }

    public ServiceResult<Void> removeStudent(
            User requester,
            String studentEnrollment,
            String classGroupCode) {
        if (!isUserAuthorized(requester, List.of(Role.ADMIN))) {
            return new ServiceResult<>(false, "Usuário não autorizado.", null);
        }
        try {
            Student student = this.studentRepository.getStudentByEnrollment(studentEnrollment);
            ClassGroup classGroup = this.classGroupRepository.getClassGroupByCode(classGroupCode);
            if (!isStudentEnrolled(classGroup, studentEnrollment)) {
                return new ServiceResult<>(false, "O aluno não está matriculado nesta turma.", null);
            }
            classGroup.removeStudent(student);
            return new ServiceResult<>(true, "Aluno removido da turma com sucesso.", null);
        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
    }

    public ServiceResult<Integer> createExam(
            User requester, String classGroupCode, LocalDate date, String subject) {
        if (!isUserAuthorized(requester, List.of(Role.ADMIN, Role.TEACHER))) {
            return new ServiceResult<>(false, "Usuário não autorizado.", null);
        }

        try {
            ClassGroup classGroup = this.classGroupRepository.getClassGroupByCode(classGroupCode);
            if (!isTeacherAssignedToClassGroup(requester, classGroup)) {
                return new ServiceResult<>(false, "Usuário não autorizado.", null);
            }
            int examCode = classGroup.createExam(date, subject);
            return new ServiceResult<>(true, "Prova criada com sucesso.", examCode);
        } catch (IllegalArgumentException e) {
            return new ServiceResult<Integer>(false, e.getMessage(), null);
        }
    }

    public ServiceResult<Exam> getExamByCode(User requester, String classGroupCode, int examCode) {
        if (!isUserAuthorized(requester, List.of(Role.ADMIN, Role.TEACHER))) {
            return new ServiceResult<>(false, "Usuário não autorizado.", null);
        }

        try {
            ClassGroup classGroup = this.classGroupRepository.getClassGroupByCode(classGroupCode);
            if (!isTeacherAssignedToClassGroup(requester, classGroup)) {
                return new ServiceResult<>(false, "Usuário não autorizado.", null);
            }
            Exam exam = classGroup.getExamByCode(examCode);
            return new ServiceResult<>(true, "Prova carregada com sucesso.", exam);
        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
    }

    public ServiceResult<List<Exam>> getExamsForClassGroup(User requester, String classGroupCode) {
        if (!isUserAuthorized(requester, List.of(Role.ADMIN, Role.TEACHER))) {
            return new ServiceResult<>(false, "Usuário não autorizado.", null);
        }

        try {
            ClassGroup classGroup = this.classGroupRepository.getClassGroupByCode(classGroupCode);
            if (!isTeacherAssignedToClassGroup(requester, classGroup)) {
                return new ServiceResult<>(false, "Usuário não autorizado.", null);
            }
            return new ServiceResult<>(true, "Provas carregadas com sucesso.", classGroup.getExams());
        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
    }

    public ServiceResult<String> getClassGroupCodeForStudent(
            User requester,
            String studentEnrollment) {

        if (!isUserAuthorized(requester, List.of(Role.ADMIN, Role.TEACHER, Role.STUDENT))) {
            return new ServiceResult<>(false, "Usuário não autorizado.", null);
        }
        boolean isAdmin = requester.getRole() == Role.ADMIN;
        boolean isStudentViewingSelf = requester.getRole() == Role.STUDENT
                && requester instanceof Student
                && Objects.equals(((Student) requester).getEnrollment(), studentEnrollment);
        boolean isTeacher = requester.getRole() == Role.TEACHER && requester instanceof Teacher;

        if (!isAdmin && !isStudentViewingSelf && !isTeacher) {
            return new ServiceResult<>(false, "Usuário não autorizado.", null);
        }

        try {
            this.studentRepository.getStudentByEnrollment(studentEnrollment);
            Optional<String> classGroupCode = this.classGroupRepository.getClassGroupCodeForStudent(studentEnrollment);
            if (classGroupCode.isEmpty()) {
                return new ServiceResult<>(false, "O aluno não está matriculado em uma turma.", null);
            }

            if (isTeacher) {
                ClassGroup classGroup = this.classGroupRepository.getClassGroupByCode(classGroupCode.get());
                if (classGroup.getTeacher() == null
                        || !Objects.equals(classGroup.getTeacher().getRegistration(),
                                ((Teacher) requester).getRegistration())) {
                    return new ServiceResult<>(false, "Usuário não autorizado.", null);
                }
            }

            return new ServiceResult<>(true, "Turma do aluno carregada com sucesso.", classGroupCode.get());
        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
    }

    public ServiceResult<List<ClassGroup>> getClassGroupsForTeacher(
            User requester,
            String teacherRegistration) {

        if (!isUserAuthorized(requester, List.of(Role.ADMIN, Role.TEACHER))) {
            return new ServiceResult<>(false, "Usuário não autorizado.", null);
        }
        if (requester.getRole() == Role.TEACHER
                && (!(requester instanceof Teacher)
                        || !Objects.equals(((Teacher) requester).getRegistration(), teacherRegistration))) {
            return new ServiceResult<>(false, "Usuário não autorizado.", null);
        }

        try {
            Teacher teacher = this.teacherRepository.getTeacherByRegistration(teacherRegistration);
            List<ClassGroup> classGroups = this.classGroupRepository.getClassGroups().values().stream()
                    .filter(classGroup -> classGroup.getTeacher() != null
                            && Objects.equals(classGroup.getTeacher().getRegistration(), teacher.getRegistration()))
                    .collect(Collectors.toList());
            return new ServiceResult<>(true, "Turmas do professor carregadas com sucesso.", classGroups);
        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
    }

    private String generateClassGroupCode(String courseCode) {
        Map<String, ClassGroup> classGroups = this.classGroupRepository.getClassGroups();
        long courseCount = classGroups.values().stream()
                .filter(group -> group.getCourse().getCode().equals(courseCode)).count();
        int count = (int) (courseCount);
        int yearSufix = LocalDate.now().getYear();
        String classGroupCode = "%s-%d-%d".formatted(courseCode, count + 1, yearSufix);

        return classGroupCode;

    }

    private boolean isStudentEnrolled(ClassGroup classGroup, String studentEnrollment) {
        return classGroup.getStudentList().stream()
                .anyMatch(student -> student.getEnrollment().equals(studentEnrollment));
    }

    private boolean isUserAuthorized(User user, List<Role> authorizedRoles) {
        return user != null && user.getRole() != null && authorizedRoles.contains(user.getRole());
    }

    private boolean isTeacherAssignedToClassGroup(User requester, ClassGroup classGroup) {
        if (requester.getRole() != Role.TEACHER) {
            return true;
        }
        return requester instanceof Teacher
                && classGroup.getTeacher() != null
                && Objects.equals(
                        ((Teacher) requester).getRegistration(),
                        classGroup.getTeacher().getRegistration());
    }
}
