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
            return new ServiceResult<>(false, "Usuário não autorizado.", null);
        }
        if (evaluation == null) {
            return new ServiceResult<>(false, "A avaliação é obrigatória.", null);
        }
        try {
            ClassGroup classGroup = this.classGroupRepository.getClassGroupByCode(classGroupCode);
            if (requester.getRole() == Role.TEACHER
                    && (!(requester instanceof Teacher)
                            || classGroup.getTeacher() == null
                            || !Objects.equals(
                                    ((Teacher) requester).getRegistration(),
                                    classGroup.getTeacher().getRegistration()))) {
                return new ServiceResult<>(false, "Usuário não autorizado.", null);
            }
            Exam exam = classGroup.getExamByCode(examCode);
            if (!exam.getEvaluations().contains(evaluation)) {
                return new ServiceResult<>(false, "A avaliação não pertence a esta prova.", null);
            }
        } catch (IllegalArgumentException e) {
            return new ServiceResult<>(false, e.getMessage(), null);
        }
        if (evaluation.hasAttendanceBeenRegistered() && requester.getRole() != Role.ADMIN) {
            return new ServiceResult<>(false, "Uma avaliação já lançada não pode ser editada.", null);
        }
        if (attendance == null) {
            return new ServiceResult<>(false, "A presença deve ser registrada.", null);
        }
        if (attendance && grade == null) {
            return new ServiceResult<>(false, "A nota é obrigatória para um aluno presente.", null);
        }
        if (!attendance && grade != null) {
            return new ServiceResult<>(false, "Um aluno ausente não pode receber nota.", null);
        }
        boolean recorded = evaluation.hasAttendanceBeenRegistered()
                ? evaluation.editResult(attendance, grade)
                : evaluation.recordResult(attendance, grade);
        if (!recorded) {
            return new ServiceResult<>(false, "A nota deve estar entre 0 e 10.", null);
        }

        return new ServiceResult<>(true, "Resultado lançado com sucesso.", evaluation);
    }
}
