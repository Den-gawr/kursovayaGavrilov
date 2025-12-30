import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class UserService {
    private static final String USERS_FILE = "users.csv";

    // Поиск пользователя по логину
    public Optional<User> findUser(String login) {
        try {
            List<String> lines = Files.readAllLines(Paths.get(USERS_FILE));
            for (String line : lines) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(",", -1);
                if (p.length < 3) continue;
                if (p[0].trim().equals(login)) {
                    return Optional.of(new User(p[0].trim(), p[1].trim(), p[2].trim()));
                }
            }
        } catch (IOException e) {
            System.out.println("Ошибка чтения пользователей: " + e.getMessage());
        }
        return Optional.empty();
    }

    // Проверка пароля
    public boolean checkPassword(User user, String password) {
        return user.getPassword().equals(password);
    }

    // Регистрация нового пользователя
    public void registerUser(String login, String password) {
        try {
            String role = "USER"; // по умолчанию
            String record = String.join(",", login, password, role);
            Files.write(Paths.get(USERS_FILE),
                    Collections.singletonList(record),
                    StandardOpenOption.APPEND);
            System.out.println("Пользователь зарегистрирован.");
        } catch (IOException e) {
            System.out.println("Ошибка при регистрации: " + e.getMessage());
        }
    }
}

