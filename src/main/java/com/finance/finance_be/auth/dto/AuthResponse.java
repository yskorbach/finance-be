package com.finance.finance_be.auth.dto;

public record AuthResponse(String token, Long userId, String email, String role) {}
