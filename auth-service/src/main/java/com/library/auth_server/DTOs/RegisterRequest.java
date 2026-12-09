package com.library.auth_server.DTOs;

public record RegisterRequest(String username, String email, String password) {
}
