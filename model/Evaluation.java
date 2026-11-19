package model;

public class Evaluation {
    private final Student student;
    private Double grade;
    private Boolean attendance;

    public Evaluation(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("O aluno da avaliação é obrigatório.");
        }
        this.student = student;
        this.attendance = null;
        this.grade = null;
    }

    public Student getStudent() {
        return this.student;
    }

    public Double getGrade() {
        return this.grade;
    }

    public Boolean getAttendance() {
        return this.attendance;
    }

    public boolean hasAttendanceBeenRegistered() {
        return this.attendance != null;
    }

    public boolean isPending() {
        return this.attendance == null
                || (Boolean.TRUE.equals(this.attendance) && this.grade == null);
    }

    public boolean recordResult(Boolean attendance, Double grade) {
        if (this.attendance != null
                || this.grade != null
                || attendance == null
                || (attendance && grade == null)
                || (!attendance && grade != null)
                || (grade != null && (!Double.isFinite(grade) || grade < 0 || grade > 10))) {
            return false;
        }

        this.attendance = attendance;
        this.grade = grade;
        return true;
    }

    public boolean editResult(Boolean attendance, Double grade) {
        if (attendance == null
                || (attendance && grade == null)
                || (!attendance && grade != null)
                || (grade != null && (!Double.isFinite(grade) || grade < 0 || grade > 10))) {
            return false;
        }

        this.attendance = attendance;
        this.grade = grade;
        return true;
    }
}
