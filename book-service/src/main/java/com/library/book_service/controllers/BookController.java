package com.library.book_service.controllers;

import com.library.book_service.DTOs.AvailabilityResponse;
import com.library.book_service.DTOs.BookRequest;
import com.library.book_service.entities.Book;
import com.library.book_service.services.BookService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/books")
public class BookController {

        private final BookService bookService;

        public BookController(BookService bookService) {
            this.bookService = bookService;
        }

        @GetMapping
        public List<Book> getAll() {
            return bookService.findAll();
        }

        @GetMapping("/{id}")
        public Book getById(@PathVariable Long id) {
            return bookService.findById(id);
        }

        @PostMapping
        @ResponseStatus(HttpStatus.CREATED)
        public Book create(@RequestBody BookRequest request) {
            return bookService.create(request);
        }

        @PutMapping("/{id}")
        public Book update(@PathVariable Long id, @RequestBody BookRequest request) {
            return bookService.update(id, request);
        }

        @DeleteMapping("/{id}")
        @ResponseStatus(HttpStatus.NO_CONTENT)
        public void delete(@PathVariable Long id) {
            bookService.delete(id);
        }

        @GetMapping("/{id}/availability")
        public AvailabilityResponse getAvailability(@PathVariable Long id) {
            return bookService.getAvailability(id);
        }

        @PutMapping("/{id}/borrow")
        public AvailabilityResponse borrow(@PathVariable Long id) {
            return bookService.borrowCopy(id);
        }

        @PutMapping("/{id}/return")
        public AvailabilityResponse giveBack(@PathVariable Long id) {
            return bookService.returnCopy(id);
        }
}
