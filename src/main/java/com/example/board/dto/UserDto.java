package com.example.board.dto;

import com.example.board.model.Role;
import java.time.LocalDateTime;

public record UserDto(
    Long id,
    String login,
    String name,
    String email,
    Role role,
    boolean blocked,
    LocalDateTime createdAt
) {}