package com.example.board.dto;

public record RegisterRequest(
        String login,
        String name,
        String email,
        String password
) {}