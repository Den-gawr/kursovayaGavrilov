import java.util.*;
import java.nio.file.*;
import java.io.*;

public class DormitoryApp {
    private static final Scanner SCANNER = new Scanner(System.in);

    public static void main(String[] args) {
        StudentService studentService = new StudentService();
        UserService userService = new UserService();

        System.out.println("=== Система распределения мест в общежитии ===");

        String role = entryMenu(userService);
        if (role == null) {
            System.out.println("Завершение работы.");
            return;
        }

        if ("ADMIN".equalsIgnoreCase(role)) {
            adminMenu(studentService);
        } else {
            userMenu(studentService);
        }
    }

    // --- Главное меню входа/регистрации ---
    private static String entryMenu(UserService userService) {
        while (true) {
            System.out.println("\nВыберите действие:");
            System.out.println("1. Войти");
            System.out.println("2. Создать нового пользователя");
            System.out.println("3. Выход");
            System.out.print("Ваш выбор: ");
            String choice = SCANNER.nextLine().trim();

            switch (choice) {
                case "1":
                    return login(userService);
                case "2":
                    register(userService);
                    break;
                case "3":
                    return null;
                default:
                    System.out.println("Неверный выбор.");
            }
        }
    }

    // --- Вход ---
    private static String login(UserService userService) {
        System.out.print("Логин: ");
        String login = SCANNER.nextLine().trim();
        Optional<User> userOpt = userService.findUser(login);

        if (userOpt.isEmpty()) {
            System.out.println("Пользователь не найден.");
            return null;
        }

        User user = userOpt.get();

        while (true) {
            System.out.print("Пароль: ");
            String password = SCANNER.nextLine().trim();

            if (userService.checkPassword(user, password)) {
                System.out.println("Успешный вход как " + user.getRole());
                return user.getRole();
            } else {
                System.out.println("Неверный пароль. Попробуйте снова.");
            }
        }
    }

    // --- Регистрация ---
    private static void register(UserService userService) {
        System.out.print("Введите новый логин: ");
        String login = SCANNER.nextLine().trim();
        if (login.isEmpty()) {
            System.out.println("Ошибка: логин не может быть пустым.");
            return;
        }
        System.out.print("Введите пароль: ");
        String password = SCANNER.nextLine().trim();
        userService.registerUser(login, password);
    }

    // --- Меню администратора ---
    private static void adminMenu(StudentService studentService) {
        while (true) {
            System.out.println("\n=== Меню администратора ===");
            System.out.println("1. Показать всех студентов");
            System.out.println("2. Добавить студента");
            System.out.println("3. Редактировать студента");
            System.out.println("4. Удалить студента");
            System.out.println("5. Сформировать очередь");
            System.out.println("6. Выход");
            System.out.print("Выбор: ");
            String choice = SCANNER.nextLine().trim();

            List<Student> students = studentService.loadStudents();

            switch (choice) {
                case "1":
                    printStudents(students);
                    break;
                case "2":
                    Student s = inputStudent();
                    students.add(s);
                    studentService.saveStudents(students);
                    System.out.println("Студент добавлен.");
                    break;
                case "3":
                    editStudent(students, studentService);
                    break;
                case "4":
                    deleteStudent(students, studentService);
                    break;
                case "5":
                    double minSalary = readDouble("Введите минимальную зарплату: ");
                    List<Student> order = studentService.allocateOrder(students, minSalary);
                    System.out.println("Очередность предоставления места:");
                    printStudents(order);
                    break;
                case "6":
                    return;
                default:
                    System.out.println("Неверный выбор.");
            }
        }
    }

    // --- Меню пользователя ---
    private static void userMenu(StudentService studentService) {
        while (true) {
            System.out.println("\n=== Меню пользователя ===");
            System.out.println("1. Показать всех студентов");
            System.out.println("2. Показать очередь");
            System.out.println("3. Выход");
            System.out.print("Выбор: ");
            String choice = SCANNER.nextLine().trim();

            List<Student> students = studentService.loadStudents();

            switch (choice) {
                case "1":
                    printStudents(students);
                    break;
                case "2":
                    double minSalary = readDouble("Введите минимальную зарплату: ");
                    List<Student> order = studentService.allocateOrder(students, minSalary);
                    System.out.println("Очередность предоставления места:");
                    printStudents(order);
                    break;
                case "3":
                    return;
                default:
                    System.out.println("Неверный выбор.");
            }
        }
    }

    // --- Вспомогательные методы ---
    private static void printStudents(List<Student> students) {
        if (students.isEmpty()) {
            System.out.println("(список пуст)");
            return;
        }
        int i = 1;
        for (Student s : students) {
            System.out.printf("%d. %s%n", i++, s.toString());
        }
    }

    private static Student inputStudent() {
        System.out.print("ФИО: ");
        String fio = SCANNER.nextLine().trim();
        int group = readInt("Группа (6 цифр): ");
        double avg = readDouble("Средний балл: ");
        boolean part = readBooleanTrueFalse("Участвовал в общественной деятельности? (true/false): ");
        double income = readDouble("Доход на одного члена семьи: ");
        return new Student(fio, String.valueOf(group), avg, part, income);
    }

    private static void editStudent(List<Student> students, StudentService studentService) {
        System.out.print("Введите ФИО студента для редактирования: ");
        String fio = SCANNER.nextLine().trim();

        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            if (s.getFio().equalsIgnoreCase(fio)) {
                System.out.println("Редактирование данных студента: " + s);

                String newGroup = String.valueOf(readInt("Новая группа (6 цифр): "));
                double newAvg = readDouble("Новый средний балл: ");
                boolean newPart = readBooleanTrueFalse("Участвовал в общественной деятельности? (true/false): ");
                double newIncome = readDouble("Новый доход на одного члена семьи: ");

                Student updated = new Student(s.getFio(), newGroup, newAvg, newPart, newIncome);
                students.set(i, updated);

                studentService.saveStudents(students);
                System.out.println("Данные студента обновлены.");
                return;
            }
        }
        System.out.println("Студент с таким ФИО не найден.");
    }

    private static void deleteStudent(List<Student> students, StudentService studentService) {
        System.out.print("Введите ФИО студента для удаления: ");
        String fio = SCANNER.nextLine().trim();

        Iterator<Student> iterator = students.iterator();
        while (iterator.hasNext()) {
            Student s = iterator.next();
            if (s.getFio().equalsIgnoreCase(fio)) {
                iterator.remove();
                studentService.saveStudents(students);
                System.out.println("Студент удалён.");
                return;
            }
        }
        System.out.println("Студент с таким ФИО не найден.");
    }

    // --- Валидаторы ---
    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = SCANNER.nextLine().trim();
            try {
                return Double.parseDouble(line.replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: введите корректное число.");
            }
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = SCANNER.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: введите целое число.");
            }
        }
    }

    private static boolean readBooleanTrueFalse(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = SCANNER.nextLine().trim().toLowerCase();
            if ("true".equals(input)) {
                return true;
            } else if ("false".equals(input)) {
                return false;
            } else {
                System.out.println("Ошибка: введите строго 'true' или 'false'.");
            }
        }
    }
}


