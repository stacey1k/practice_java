package com.example.board.console;

import com.example.board.dto.LoginRequest;
import com.example.board.dto.RegisterRequest;
import com.example.board.dto.UserDto;
import com.example.board.model.Role;
import com.example.board.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import jakarta.annotation.Nonnull;
import java.util.Scanner;

@Component
@RequiredArgsConstructor
public class ConsoleRunner implements CommandLineRunner {

    private final UserService userService;
    private final Scanner scanner = new Scanner(System.in);
    private UserDto currentUser = null;

    @Override
    public void run(@Nonnull String... args) {
        // Создание админа при старте
        userService.createAdminIfNotExists();

        System.out.println("\n\n=-=-= Добро пожаловать в электронную доску объявлений =-=-=");
        while (true) {
            if (currentUser == null) {
                showUnauthorizedMenu();
            } else {
                showAuthorizedMenu();
            }
        }
    }

    // Меню для неавторизованного пользователя
    private void showUnauthorizedMenu() {
        System.out.println("\n--- Меню ---");
        System.out.println("1. Регистрация");
        System.out.println("2. Вход");
        System.out.println("0. Выход");
        System.out.print("Выберите пункт: ");

        int choice = readInt();
        switch (choice) {
            case 1 -> register();
            case 2 -> login();
            case 0 -> {
                System.out.println("До свидания!");
                System.exit(0);
            }
            default -> System.out.println("Неверный выбор.");
        }
    }

    // Меню для авторизованного пользователя
    private void showAuthorizedMenu() {
        System.out.println("\n--- Вы вошли как " + currentUser.login() + " ---");

        // Для заблокированного пользователя
        if (currentUser.blocked()) {
            System.out.println("Внимание: Ваш аккаунт заблокирован! Доступен только просмотр объявлений.");
            System.out.println("1. Мой профиль");
            System.out.println("2. Смотреть чужие объявления");
            System.out.println("3. Выйти из аккаунта");
            System.out.println("0. Выход из приложения");
            System.out.print("Выберите пункт: ");

            int choice = readInt();
            switch (choice) {
                case 1 -> showProfile();
                case 2 -> System.out.println("Функция просмотра чужих объявлений будет реализована позже.");
                case 3 -> {
                    currentUser = null;
                    System.out.println("Вы вышли из аккаунта.");
                }
                case 0 -> {
                    System.out.println("До свидания!");
                    System.exit(0);
                }
                default -> System.out.println("Неверный выбор.");
            }
            return;
        }

        // Для незаблокированного пользователя
        System.out.println("1. Мой профиль");
        System.out.println("2. Создать объявление");
        System.out.println("3. Редактировать свое объявление");
        System.out.println("4. Деактивировать/активировать свое объявление");
        System.out.println("5. Смотреть чужие объявления");
        System.out.println("6. Выйти из аккаунта");
        if (currentUser.role() == Role.ADMIN) {
            System.out.println("7. Заблокировать/разблокировать пользователя");
            System.out.println("8. Деактивировать объявление пользователя");
        }
        System.out.println("0. Выход из приложения");
        System.out.print("Выберите пункт: ");

        int choice = readInt();
        switch (choice) {
            case 1 -> showProfile();
            case 2 -> System.out.println("Функция создания объявления будет реализована позже.");
            case 3 -> System.out.println("Функция редактирования объявления будет реализована позже.");
            case 4 -> System.out.println("Функция изменения статуса объявления будет реализована позже.");
            case 5 -> System.out.println("Функция просмотра чужих объявлений будет реализована позже.");
            case 6 -> {
                currentUser = null;
                System.out.println("Вы вышли из аккаунта.");
            }
            case 7 -> {
                if (currentUser.role() == Role.ADMIN) {
                    blockUser();
                } else {
                    System.out.println("Неверный выбор.");
                }
            }
            case 8 -> {
                if (currentUser.role() == Role.ADMIN) {
                    System.out.println("Функция деактивации объявлений пользователей будет реализована позже.");
                } else {
                    System.out.println("Неверный выбор.");
                }
            }
            case 0 -> {
                System.out.println("До свидания!");
                System.exit(0);
            }
            default -> System.out.println("Неверный выбор.");
        }
    }

    private void register() {
        System.out.print("\nВведите логин: ");
        String login = scanner.nextLine();

        System.out.print("Введите имя: ");
        String name = scanner.nextLine();

        System.out.print("Введите почту: ");
        String email = scanner.nextLine();

        System.out.print("Введите пароль: ");
        String password = scanner.nextLine();

        RegisterRequest request = new RegisterRequest(login, name, email, password);

        try {
            UserDto dto = userService.register(request);
            System.out.println("\nРегистрация прошла успешно! Пользователь " + dto.login() + " создан.");
            System.out.println("\nНажмите Enter, чтобы продолжить...");
            scanner.nextLine();
        } catch (RuntimeException e) {
            System.out.println("Ошибка регистрации: " + e.getMessage());
        }
    }

    private void login() {
        System.out.print("\nВведите логин: ");
        String login = scanner.nextLine();

        System.out.print("Введите пароль: ");
        String password = scanner.nextLine();

        LoginRequest request = new LoginRequest(login, password);

        try {
            UserDto dto = userService.login(request);
            currentUser = dto;
            System.out.println("\nДобро пожаловать, " + dto.name() + "!");
        } catch (RuntimeException e) {
            System.out.println("Ошибка входа: " + e.getMessage());
        }
    }

    private void showProfile() {
        if (currentUser == null) {
            return;
        }
        System.out.println("\n--- Профиль ---");
        System.out.println("ID: " + currentUser.id());
        System.out.println("Логин: " + currentUser.login());
        System.out.println("Имя: " + currentUser.name());
        System.out.println("Почта: " + currentUser.email());
        System.out.println("Роль: " + currentUser.role());
        System.out.println("Заблокирован: " + (currentUser.blocked() ? "Да" : "Нет"));
        System.out.println("Дата регистрации: " + currentUser.createdAt());

        System.out.println("\nНажмите Enter, чтобы вернуться в меню...");
        scanner.nextLine();
    }

    // Только для админа
    private void blockUser() {
        System.out.print("Введите логин пользователя: ");
        String login = scanner.nextLine();

        boolean blocked;
        while (true) {
            System.out.print("Заблокировать? (true/false): ");
            String input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("true")) {
                blocked = true;
                break;
            } else if (input.equals("false")) {
                blocked = false;
                break;
            } else {
                System.out.println("Ошибка: введите 'true' или 'false'.");
            }
        }

        try {
            userService.setBlocked(login, blocked);
            System.out.println("\nСтатус блокировки пользователя " + login + " обновлен.");
            System.out.println("\nНажмите Enter, чтобы продолжить...");
            scanner.nextLine();
        } catch (RuntimeException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    // Вспомогательные методы
    private int readInt() {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.print("Пожалуйста, введите число: ");
            }
        }
    }
}