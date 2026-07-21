package com.example.board.service;

import com.example.board.dto.LoginRequest;
import com.example.board.dto.RegisterRequest;
import com.example.board.dto.UserDto;
import com.example.board.model.Role;
import com.example.board.model.User;
import com.example.board.repository.UserRepository;
import com.example.board.utils.PasswordEncoder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private static final String EMAIL_PATTERN = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    private static final String LOGIN_PATTERN = "^[A-Za-z0-9_]+$";

    @Transactional
    public UserDto register(RegisterRequest request) {
        if (!isValidEmail(request.email())) {
            throw new RuntimeException("Некорректный адрес электронной почты (пример корректного адреса: user@example.com)");
        }
        if (!isValidLogin(request.login())) {
            throw new RuntimeException("Логин может содержать только латинские буквы, цифры, подчеркивание и должен быть не короче 2 символов");
        }

        if (userRepository.existsByLogin(request.login())) {
            throw new RuntimeException("Логин уже занят");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new RuntimeException("Почта уже занята");
        }

        User user = new User();
        user.setLogin(request.login());
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.USER);
        user.setBlocked(false);

        User saved = userRepository.save(user);

        return convertToDto(saved);
    }

    public UserDto login(LoginRequest request) {
        User user = userRepository.findByLogin(request.login());

        if (user == null) {
            throw new RuntimeException("Пользователь с таким логином не найден");
        }
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new RuntimeException("Неверный пароль");
        }

        return convertToDto(user);
    }

    // Для админа
    @Transactional
    public void setBlocked(String login, boolean blocked) {
        User user = userRepository.findByLogin(login);
        if (user == null) {
            throw new RuntimeException("Пользователь не найден");
        }

        if (user.getRole() == Role.ADMIN) {
            throw new RuntimeException("Нельзя заблокировать администратора");
        }

        user.setBlocked(blocked);
        userRepository.save(user);
    }

    // Создание админа
    @Transactional
    public void createAdminIfNotExists() {
        String adminLogin = "admin";
        if (!userRepository.existsByLogin(adminLogin)) {
            User admin = new User();
            admin.setLogin(adminLogin);
            admin.setPassword(passwordEncoder.encode("admin1234"));
            admin.setName("Администратор");
            admin.setEmail("admin@example.com");
            admin.setRole(Role.ADMIN);
            admin.setBlocked(false);

            userRepository.save(admin);
            System.out.println("\nАдминистратор создан: логин - admin, пароль установлен.");
        }
    }

    // Вспомогательные методы
    // Пока что маппинг ручной
    private UserDto convertToDto(User user) {
        return new UserDto(
                user.getId(),
                user.getLogin(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.isBlocked(),
                user.getCreatedAt()
        );
    }

    private boolean isValidEmail(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }
        return email.matches(EMAIL_PATTERN);
    }

    private boolean isValidLogin(String login) {
        if (login == null || login.isBlank()) {
            return false;
        }
        if (login.length() < 2) {
            return false;
        }
        return login.matches(LOGIN_PATTERN);
    }
}