package com.library.book_service.DTOs;

public record BookRequest(
        String title,
        String author,
        String isbn,
        String category,
        int quantity
) {}
