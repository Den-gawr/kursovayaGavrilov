import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

public class StudentService {
    private static final String STUDENTS_FILE = "students.csv";

    // Загрузка студентов из файла
    public List<Student> loadStudents() {
        List<Student> list = new ArrayList<>();
        try {
            List<String> lines = Files.readAllLines(Paths.get(STUDENTS_FILE));
            for (String line : lines) {
                if (line.trim().isEmpty()) continue;
                Student s = Student.fromCsv(line);
                if (s != null) list.add(s);
            }
        } catch (IOException e) {
            System.out.println("Ошибка чтения студентов: " + e.getMessage());
        }
        return list;
    }

    // Сохранение студентов в файл
    public void saveStudents(List<Student> students) {
        try (BufferedWriter bw = Files.newBufferedWriter(Paths.get(STUDENTS_FILE))) {
            for (Student s : students) {
                bw.write(s.toCsv());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Ошибка сохранения студентов: " + e.getMessage());
        }
    }

    // Алгоритм очередности
    public List<Student> allocateOrder(List<Student> students, double minSalary) {
        double threshold = 2.0 * minSalary;

        List<Student> priority = students.stream()
                .filter(s -> s.getIncomePerPerson() < threshold)
                .collect(Collectors.toList());

        List<Student> others = students.stream()
                .filter(s -> s.getIncomePerPerson() >= threshold)
                .collect(Collectors.toList());

        Comparator<Student> comparator = Comparator
                .comparingDouble(Student::getAvgGrade).reversed()
                .thenComparing(Student::isParticipates, Comparator.reverseOrder())
                .thenComparing(Student::getFio, String.CASE_INSENSITIVE_ORDER);

        priority.sort(comparator);
        others.sort(comparator);

        List<Student> result = new ArrayList<>();
        result.addAll(priority);
        result.addAll(others);
        return result;
    }
}

