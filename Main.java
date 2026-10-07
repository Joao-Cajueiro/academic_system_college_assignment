import model.*;

public class Main {
    public static void main(String[] args) {
        Course ads = new Course("Análise e Desenvolvimento de Sistemas", "ADS-2026", 2200);
        Student student1 = new Student("João Victor", 20260001, ads);

        System.out.println("Aluno 1: " + student1.getName());
        System.out.println("Curso: %s | %s".formatted(
                student1.getCourse().getName(),
                student1.getCourse().getCode()));

    }
}
