package com.library.auth_server.DTOs;

public record AuthResponse(String token, String username, String role) {
}
