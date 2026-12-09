package com.library.loan_service.client;

import com.library.loan_service.DTOs.AvailabilityResponse;
import com.library.loan_service.DTOs.BookDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

@FeignClient(name = "book-service")
public interface BookClient {

    @GetMapping("/books/{id}")
    BookDto getBook(@PathVariable("id") Long id);

    @GetMapping("/books/{id}/availability")
    AvailabilityResponse getAvailability(@PathVariable("id") Long id);

    @PutMapping("/books/{id}/borrow")
    AvailabilityResponse borrow(@PathVariable("id") Long id);

    @PutMapping("/books/{id}/return")
    AvailabilityResponse giveBack(@PathVariable("id") Long id);
}
