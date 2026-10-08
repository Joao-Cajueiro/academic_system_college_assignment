import model.*;

public class Main {
    public static void main(String[] args) {
        Course ads = new Course("Análise e Desenvolvimento de Sistemas", "ADS-2026", 2200);
        Student student1 = new Student("João Victor", 20260001, ads);
        Teacher teacher1 = new Teacher("Alan Turing", "Computer Science", "2026001");
        ClassGroup adsClass = new ClassGroup("ADS-2026/2", teacher1, ads);

        adsClass.printSummary();
        adsClass.addStudent(student1);
        adsClass.printSummary();

    }
}
