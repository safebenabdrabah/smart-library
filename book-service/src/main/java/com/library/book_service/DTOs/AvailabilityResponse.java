package com.library.book_service.DTOs;

public record AvailabilityResponse(
        Long id,
        boolean available
) {}
