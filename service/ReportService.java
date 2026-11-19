package service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import repository.*;
import model.*;
import dto.*;

public class ReportService {
    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final ClassGroupRepository classGroupRepository;

    public ReportService(
            CourseRepository courseRepository,
            StudentRepository studentRepository,
            TeacherRepository teacherRepository,
            ClassGroupRepository classGroupRepository) {
        this.courseRepository = courseRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.classGroupRepository = classGroupRepository;
    }

    public CourseRepository getCourseRepository() {
        return this.courseRepository;
    }

    public StudentRepository getStudentRepository() {
        return this.studentRepository;
    }

    public TeacherRepository getTeacherRepository() {
        return this.teacherRepository;
    }

    public ClassGroupRepository getClassGroupRepository() {
        return this.classGroupRepository;
    }

    public ServiceResult<CourseReport> generateCourseReport(String courseCode) {
        try {
            Course course = this.courseRepository.getCourseByCode(courseCode);
            return new ServiceResult<>(true, "Relatório do curso gerado com sucesso.", course.generateReport());
        } catch (IllegalArgumentException e) {
            return new ServiceResult<CourseReport>(false, e.getMessage(), null);
        }
    }

    public ServiceResult<StudentReport> generateStudentReport(String studentEnrollment) {
        try {
            Student student = this.studentRepository.getStudentByEnrollment(studentEnrollment);
            return new ServiceResult<>(true, "Relatório do aluno gerado com sucesso.", student.generateReport());
        } catch (IllegalArgumentException e) {
            return new ServiceResult<StudentReport>(false, e.getMessage(), null);
        }
    }

    public ServiceResult<TeacherReport> generateTeacherReport(String teacherRegistration) {
        try {
            Teacher teacher = this.teacherRepository.getTeacherByRegistration(teacherRegistration);
            return new ServiceResult<>(true, "Relatório do professor gerado com sucesso.", teacher.generateReport());
        } catch (IllegalArgumentException e) {
            return new ServiceResult<TeacherReport>(false, e.getMessage(), null);
        }
    }

    public ServiceResult<ClassGroupReport> getClassGroupReport(String classGroupCode) {
        try {
            ClassGroup classGroup = this.classGroupRepository.getClassGroupByCode(classGroupCode);
            ClassGroupReport report = new ClassGroupReport(classGroup, createExamReports(classGroup));

            return new ServiceResult<>(true, "", report);
        } catch (IllegalArgumentException e) {
            return new ServiceResult<ClassGroupReport>(false, e.getMessage(), null);
        }
    }

    public ServiceResult<List<ExamSummaryReport>> generateExamReportsForClassGroup(String classGroupCode) {
        try {
            ClassGroup classGroup = this.classGroupRepository.getClassGroupByCode(classGroupCode);
            return new ServiceResult<>(
                    true,
                    "Relatórios das provas gerados com sucesso.",
                    createExamReports(classGroup));
        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
    }

    public ServiceResult<List<Exam>> getExamsForClassGroup(User requester, String classGroupCode) {
        if (requester == null
                || requester.getRole() == null
                || !List.of(Role.ADMIN, Role.TEACHER).contains(requester.getRole())) {
            return new ServiceResult<>(false, "Usuário não autorizado.", null);
        }
        try {
            ClassGroup classGroup = this.classGroupRepository.getClassGroupByCode(classGroupCode);
            if (requester.getRole() == Role.TEACHER
                    && (!(requester instanceof Teacher)
                            || classGroup.getTeacher() == null
                            || !java.util.Objects.equals(
                                    ((Teacher) requester).getRegistration(),
                                    classGroup.getTeacher().getRegistration()))) {
                return new ServiceResult<>(false, "Usuário não autorizado.", null);
            }
            return new ServiceResult<>(true, "Provas carregadas com sucesso.", classGroup.getExams());
        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
    }

    public ServiceResult<List<StudentReport>> generateStudentReportsForClassGroup(String classGroupCode) {
        try {
            ClassGroup classGroup = this.classGroupRepository.getClassGroupByCode(classGroupCode);
            List<Student> studentList = classGroup.getStudentList();
            List<StudentReport> studentReports = new ArrayList<>();
            for (Student student : studentList) {
                studentReports.add(new StudentReport(student));
            }
            return new ServiceResult<>(true, "Relatórios dos alunos gerados com sucesso.", studentReports);
        } catch (IllegalArgumentException e) {
            return new ServiceResult<List<StudentReport>>(false, e.getMessage(), null);
        }

    }

    public ServiceResult<List<EvaluationReport>> generateStudentEvaluationReport(
            String classGroupCode, String studentEnrollment) {
        try {
            ClassGroup classGroup = this.classGroupRepository.getClassGroupByCode(classGroupCode);
            Student student = this.studentRepository.getStudentByEnrollment(studentEnrollment);
            List<EvaluationReport> evaluationReports = new ArrayList<>();

            for (Exam exam : classGroup.getExams()) {
                for (Evaluation evaluation : exam.getEvaluations()) {
                    if (evaluation.getStudent().getEnrollment().equals(student.getEnrollment())) {
                        evaluationReports.add(new EvaluationReport(classGroupCode, exam, evaluation));
                    }
                }
            }
            return new ServiceResult<List<EvaluationReport>>(
                    true,
                    "Relatórios das avaliações gerados com sucesso.",
                    evaluationReports);
        } catch (IllegalArgumentException e) {
            return new ServiceResult<List<EvaluationReport>>(false, e.getMessage(), null);
        }
    }

    public ServiceResult<List<EvaluationReport>> generateEvaluationReportsForExam(
            String classGroupCode, int examCode) {
        try {
            ClassGroup classGroup = this.classGroupRepository.getClassGroupByCode(classGroupCode);
            Exam exam = classGroup.getExamByCode(examCode);
            List<EvaluationReport> evaluationReports = exam.getEvaluations().stream()
                    .map(evaluation -> new EvaluationReport(classGroupCode, exam, evaluation))
                    .toList();
            return new ServiceResult<>(
                    true,
                    "Relatórios das avaliações da prova gerados com sucesso.",
                    evaluationReports);
        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
    }

    private List<ExamSummaryReport> createExamReports(ClassGroup classGroup) {
        return classGroup.getExamsByCode().entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> new ExamSummaryReport(entry.getKey(), entry.getValue()))
                .toList();
    }

}
