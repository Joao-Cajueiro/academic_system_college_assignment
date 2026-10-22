import java.util.ArrayList;
import model.*;

public class Main {
    public static void main(String[] args) {
        Course ads = new InPersonCourse("Análise e Desenvolvimento de Sistemas", "ADS", 2200,
                "2A");
        Student student1 = new Student("João Victor", 20260001, ads);
        Teacher teacher1 = new Teacher("Alan Turing", "Computer Science", "2026001");
        ClassGroup adsClass = new ClassGroup("ADS-2026/2", teacher1, ads);

        adsClass.addStudent(student1);
        Evaluation student1Eval = new Evaluation(student1, 8.0);
        adsClass.addEvaluation(student1Eval);
        adsClass.addEvaluation(new Evaluation(student1, 9.9));
        ArrayList<Evaluation> evals = adsClass.getStudentEvaluations();

        for (int i = 0; i < evals.size(); i++) {
            System.out.println("Nota %d:\n    -> %s\n    -> %.2f".formatted(
                    i, evals.get(i).getStudent().getName(), evals.get(i).getGrade()));
        }

        ads.printCourseDetails();
    }
}
