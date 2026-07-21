package com.example.board.dto;

public record LoginRequest(
        String login,
        String password
) {}