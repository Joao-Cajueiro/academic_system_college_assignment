package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ClassGroup {
    private String code;
    private Teacher teacher;
    private Course course;
    private ArrayList<Student> studentList;
    private final Map<Integer, Exam> exams;
    private int nextExamCode;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Teacher getTeacher() {
        return teacher;
    }

    public void setTeacher(Teacher teacher) {
        validateTeacherSpecialty(teacher);
        this.teacher = teacher;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        if (this.teacher != null && course != null && this.teacher.getSpecialty() != null
                && !course.getCode().equals(this.teacher.getSpecialty().getCode())) {
            throw new IllegalArgumentException("A especialidade do professor deve corresponder ao curso da turma.");
        }
        this.course = course;
    }

    public ArrayList<Student> getStudentList() {
        return studentList;
    }

    public void setStudentList(ArrayList<Student> studentList) {
        this.studentList = studentList;
    }

    public List<Exam> getExams() {
        return List.copyOf(this.exams.values());
    }

    public Map<Integer, Exam> getExamsByCode() {
        return Map.copyOf(this.exams);
    }

    public ClassGroup(String code, Teacher teacher, Course course) {
        this.code = code;
        this.course = course;
        validateTeacherSpecialty(teacher);
        this.teacher = teacher;
        this.studentList = new ArrayList<>();
        this.exams = new LinkedHashMap<>();
        this.nextExamCode = 1;
    }

    private void validateTeacherSpecialty(Teacher teacher) {
        if (teacher == null) {
            return;
        }
        if (this.course == null || teacher.getSpecialty() == null
                || !this.course.getCode().equals(teacher.getSpecialty().getCode())) {
            throw new IllegalArgumentException("A especialidade do professor deve corresponder ao curso da turma.");
        }
    }

    public void addStudent(Student student) {
        this.studentList.add(student);
    }

    public void removeStudent(Student student) {
        this.studentList.remove(student);
    }

    public int createExam(LocalDate date, String subject) {
        if (this.studentList.isEmpty()) {
            throw new IllegalArgumentException("Não é possível criar uma prova para uma turma sem alunos.");
        }
        Exam exam = new Exam(date, subject, this.studentList);
        int examCode = this.nextExamCode++;
        this.exams.put(examCode, exam);
        return examCode;
    }

    public Exam getExamByCode(int examCode) {
        Exam exam = this.exams.get(examCode);
        if (exam == null) {
            throw new IllegalArgumentException("O código da prova não foi encontrado.");
        }
        return exam;
    }

    public void removeExam(int examCode) {
        this.exams.remove(examCode);
    }

    public Summary getSummary() {
        int totalStudents = this.studentList.size();
        Summary summary = new Summary(this.code, this.teacher, this.course, totalStudents);
        return summary;
    }

    public void printSummary() {
        Summary summary = getSummary();
        System.out.println(
                "Resumo da turma " + summary.classCode + "\nProfessor: " + summary.groupTeacher.getName()
                        + "\nCurso: " + summary.groupCourse.getName() + "\nTotal de alunos: " + summary.totalStudents);
    }

    private class Summary {
        private final String classCode;
        private final Teacher groupTeacher;
        private final Course groupCourse;
        private final int totalStudents;

        private Summary(String code, Teacher teacher, Course course, int totalStudents) {
            this.classCode = code;
            this.groupTeacher = teacher;
            this.groupCourse = course;
            this.totalStudents = totalStudents;
        }
    }
}
