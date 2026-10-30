package service;

import model.Evaluation;
import model.Student;

public class EvaluationService {
    public ServiceResult<Evaluation> assignEvaluationResult(Student student, double grade) {
        try {
            Evaluation evaluation = new Evaluation(student, grade);
            return new ServiceResult<>(true, "Successfully assigned result", evaluation);
        } catch (IllegalArgumentException e) {
            return new ServiceResult<Evaluation>(false, e.getMessage(), null);
        }
    }

}
