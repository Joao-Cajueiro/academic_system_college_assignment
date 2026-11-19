package model;

import java.time.LocalDate;
import java.util.List;

public class Exam {
    private final LocalDate date;
    private final String subject;
    private final List<Evaluation> evaluations;

    public Exam(LocalDate date, String subject, List<Student> students) {
        if (date == null) {
            throw new IllegalArgumentException("A data da prova é obrigatória.");
        }
        if (subject == null || subject.isBlank()) {
            throw new IllegalArgumentException("A disciplina da prova é obrigatória.");
        }
        if (students == null) {
            throw new IllegalArgumentException("Os alunos da prova são obrigatórios.");
        }

        this.date = date;
        this.subject = subject;
        this.evaluations = students.stream()
                .map(Evaluation::new)
                .toList();
    }

    public LocalDate getDate() {
        return this.date;
    }

    public String getSubject() {
        return this.subject;
    }

    public List<Evaluation> getEvaluations() {
        return this.evaluations;
    }
}
