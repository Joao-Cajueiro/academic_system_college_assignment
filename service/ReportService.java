package service;

import java.util.ArrayList;
import java.util.List;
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

    public ServiceResult<CourseReport> generateCourseReport(String courseCode) {
        try {
            Course course = this.courseRepository.getCourseByCode(courseCode);
            return new ServiceResult<>(true, "Generated course report successfully", course.generateReport());
        } catch (IllegalArgumentException e) {
            return new ServiceResult<CourseReport>(false, e.getMessage(), null);
        }
    }

    public ServiceResult<StudentReport> generateStudentReport(String studentEnrollment) {
        try {
            Student student = this.studentRepository.getStudentByEnrollment(studentEnrollment);
            return new ServiceResult<>(true, "Generated student report successfully", student.generateReport());
        } catch (IllegalArgumentException e) {
            return new ServiceResult<StudentReport>(false, e.getMessage(), null);
        }
    }

    public ServiceResult<TeacherReport> generateTeacherReport(String teacherRegistration) {
        try {
            Teacher teacher = this.teacherRepository.getTeacherByRegistration(teacherRegistration);
            return new ServiceResult<>(true, "Generated teacher report successfully", teacher.generateReport());
        } catch (IllegalArgumentException e) {
            return new ServiceResult<TeacherReport>(false, e.getMessage(), null);
        }
    }

    public ServiceResult<ClassGroupReport> getClassGroupReport(String classGroupCode) {
        try {
            ClassGroup classGroup = this.classGroupRepository.getClassGroupByCode(classGroupCode);
            ClassGroupReport report = new ClassGroupReport(classGroup);

            return new ServiceResult<>(true, "", report);
        } catch (IllegalArgumentException e) {
            return new ServiceResult<ClassGroupReport>(false, e.getMessage(), null);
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
            return new ServiceResult<>(true, "Generated student reports successfully", studentReports);
        } catch (IllegalArgumentException e) {
            return new ServiceResult<List<StudentReport>>(false, e.getMessage(), null);
        }

    }

    public ServiceResult<List<EvaluationReport>> generateStudentEvaluationReport(
            String classGroupCode, String studentEnrollment) {
        try {
            ClassGroup classGroup = this.classGroupRepository.getClassGroupByCode(classGroupCode);
            Student student = this.studentRepository.getStudentByEnrollment(studentEnrollment);
            List<Evaluation> evaluations = classGroup.getStudentEvaluations();
            List<EvaluationReport> evaluationReports = new ArrayList<>();

            for (Evaluation evaluation : evaluations) {
                if (evaluation.getStudent().getEnrollment().equals(student.getEnrollment())) {
                    evaluationReports.add(new EvaluationReport(classGroupCode, evaluation));
                }
            }
            return new ServiceResult<List<EvaluationReport>>(
                    true,
                    "Generated evaluation reports successfully",
                    evaluationReports);
        } catch (IllegalArgumentException e) {
            return new ServiceResult<List<EvaluationReport>>(false, e.getMessage(), null);
        }
    }

}
