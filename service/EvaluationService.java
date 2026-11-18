package service;

import java.util.List;
import java.util.Objects;

import model.ClassGroup;
import model.Evaluation;
import model.Exam;
import model.Role;
import model.Teacher;
import model.User;
import repository.ClassGroupRepository;

public class EvaluationService {
    private final ClassGroupRepository classGroupRepository;

    public EvaluationService(ClassGroupRepository classGroupRepository) {
        this.classGroupRepository = classGroupRepository;
    }

    public ServiceResult<Evaluation> assignEvaluationResult(
            User requester,
            String classGroupCode,
            int examCode,
            Evaluation evaluation,
            Boolean attendance,
            Double grade) {
        if (requester == null
                || requester.getRole() == null
                || !List.of(Role.ADMIN, Role.TEACHER).contains(requester.getRole())) {
            return new ServiceResult<>(false, "Unauthorized User", null);
        }
        if (evaluation == null) {
            return new ServiceResult<>(false, "Evaluation is required", null);
        }
        try {
            ClassGroup classGroup = this.classGroupRepository.getClassGroupByCode(classGroupCode);
            if (requester.getRole() == Role.TEACHER
                    && (!(requester instanceof Teacher)
                            || classGroup.getTeacher() == null
                            || !Objects.equals(
                                    ((Teacher) requester).getRegistration(),
                                    classGroup.getTeacher().getRegistration()))) {
                return new ServiceResult<>(false, "Unauthorized User", null);
            }
            Exam exam = classGroup.getExamByCode(examCode);
            if (!exam.getEvaluations().contains(evaluation)) {
                return new ServiceResult<>(false, "Evaluation does not belong to this exam", null);
            }
        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
        if (evaluation.hasAttendanceBeenRegistered() && requester.getRole() != Role.ADMIN) {
            return new ServiceResult<>(false, "An assigned evaluation cannot be edited", null);
        }
        if (attendance == null) {
            return new ServiceResult<>(false, "Attendance must be recorded", null);
        }
        if (attendance && grade == null) {
            return new ServiceResult<>(false, "A grade is required for an attending student", null);
        }
        if (!attendance && grade != null) {
            return new ServiceResult<>(false, "An absent student cannot receive a grade", null);
        }
        boolean recorded = evaluation.hasAttendanceBeenRegistered()
                ? evaluation.editResult(attendance, grade)
                : evaluation.recordResult(attendance, grade);
        if (!recorded) {
            return new ServiceResult<>(false, "Grade must be between 0 and 10", null);
        }

        return new ServiceResult<>(true, "Successfully assigned result", evaluation);
    }
}
