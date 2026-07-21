package com.example.board.utils;

import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Component;

@Component
public class PasswordEncoder {

    // Метод для хеширования пароля
    public String encode(String enteredPassword) {
        return BCrypt.hashpw(enteredPassword, BCrypt.gensalt());
    }

    // Метод для сравнения введенного пароля с хешем из БД
    public boolean matches(String enteredPassword, String encodedPassword) {
        return BCrypt.checkpw(enteredPassword, encodedPassword);
    }
}