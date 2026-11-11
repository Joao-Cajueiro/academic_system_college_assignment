package service;

import java.util.ArrayList;
import java.util.List;
import repository.*;
import model.*;
import dto.*;

public class ReportService {
    public ServiceResult<CourseReport> generateCourseReport(CourseRepository repository, String courseCode) {
        try {
            Course course = repository.getCourseByCode(courseCode);
            return new ServiceResult<>(true, "Generated course report successfully", course.generateReport());
        } catch (IllegalArgumentException e) {
            return new ServiceResult<CourseReport>(false, e.getMessage(), null);
        }
    }

    public static ServiceResult<StudentReport> generateStudentReport(StudentRepository repository,
            int studentEnrollment) {
        try {
            Student student = repository.getStudentByEnrollment(studentEnrollment);
            return new ServiceResult<>(true, "Generated student report successfully", student.generateReport());
        } catch (IllegalArgumentException e) {
            return new ServiceResult<StudentReport>(false, e.getMessage(), null);
        }
    }

    public ServiceResult<TeacherReport> generateTeacherReport(TeacherRepository repository,
            String teacherRegistration) {
        try {
            Teacher teacher = repository.getTeacherByRegistration(teacherRegistration);
            return new ServiceResult<>(true, "Generated teacher report successfully", teacher.generateReport());
        } catch (IllegalArgumentException e) {
            return new ServiceResult<TeacherReport>(false, e.getMessage(), null);
        }
    }

    public ServiceResult<ClassGroupReport> getClassGroupReport(ClassGroupRepository repository, String classGroupCode) {
        try {
            ClassGroup classGroup = repository.getClassGroupByCode(classGroupCode);
            ClassGroupReport report = new ClassGroupReport(classGroup);

            return new ServiceResult<>(true, "", report);
        } catch (IllegalArgumentException e) {
            return new ServiceResult<ClassGroupReport>(false, e.getMessage(), null);
        }
    }

    public ServiceResult<List<StudentReport>> generateStudentReportsForClassGroup(ClassGroupRepository repository,
            String classGroupCode) {
        try {
            ClassGroup classGroup = repository.getClassGroupByCode(classGroupCode);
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

    public ServiceResult<List<EvaluationReport>> generateStudentEvaluationReport(StudentRepository studentRepository,
            ClassGroupRepository repository, String classGroupCode, int studentEnrollment) {
        try {
            ClassGroup classGroup = repository.getClassGroupByCode(classGroupCode);
            ServiceResult<Student> studentQueryResult = StudentService.getStudent(studentRepository, studentEnrollment);

            if (!studentQueryResult.getSuccess()) {
                return new ServiceResult<List<EvaluationReport>>(false, studentQueryResult.getMessage(), null);
            } else {
                Student student = studentQueryResult.getData();
                List<Evaluation> evaluations = classGroup.getStudentEvaluations();
                List<EvaluationReport> evaluationReports = new ArrayList<>();

                for (Evaluation evaluation : evaluations) {
                    if (evaluation.getStudent().getEnrollment() == student.getEnrollment()) {
                        evaluationReports.add(new EvaluationReport(classGroupCode, evaluation));
                    }
                }
                return new ServiceResult<List<EvaluationReport>>(
                        true,
                        "Generated evaluation reports successfully",
                        evaluationReports);
            }
        } catch (IllegalArgumentException e) {
            return new ServiceResult<List<EvaluationReport>>(false, e.getMessage(), null);
        }
    }

}
