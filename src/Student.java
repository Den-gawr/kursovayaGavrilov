import java.util.Locale;

public class Student {
    private String fio;
    private String group;
    private double avgGrade;
    private boolean participates;
    private double incomePerPerson;

    public Student(String fio, String group, double avgGrade, boolean participates, double incomePerPerson) {
        this.fio = fio;
        this.group = group;
        this.avgGrade = avgGrade;
        this.participates = participates;
        this.incomePerPerson = incomePerPerson;
    }

    // --- метод для чтения из CSV ---
    public static Student fromCsv(String line) {
        String[] parts = line.split(",", -1);
        if (parts.length < 5) return null;
        try {
            String fio = parts[0].trim();
            String group = parts[1].trim();
            double avg = Double.parseDouble(parts[2].trim().replace(',', '.'));
            boolean part = Boolean.parseBoolean(parts[3].trim());
            double income = Double.parseDouble(parts[4].trim().replace(',', '.'));
            return new Student(fio, group, avg, part, income);
        } catch (Exception e) {
            return null;
        }
    }

    // --- метод для сохранения в CSV ---
    public String toCsv() {
        return String.join(",",
                fio,
                group,
                String.format(Locale.US, "%.2f", avgGrade),
                Boolean.toString(participates),
                String.format(Locale.US, "%.2f", incomePerPerson));
    }

    // геттеры
    public String getFio() { return fio; }
    public String getGroup() { return group; }
    public double getAvgGrade() { return avgGrade; }
    public boolean isParticipates() { return participates; }
    public double getIncomePerPerson() { return incomePerPerson; }

    @Override
    public String toString() {
        return fio + " | Группа: " + group + " | Средний: " + avgGrade +
                " | Участие: " + (participates ? "да" : "нет") +
                " | Доход: " + incomePerPerson;
    }
}
