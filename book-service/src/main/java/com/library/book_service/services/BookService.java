package com.library.book_service.services;

import com.library.book_service.DTOs.AvailabilityResponse;
import com.library.book_service.DTOs.BookRequest;
import com.library.book_service.entities.Book;
import com.library.book_service.repositories.BookRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class BookService {
    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public List<Book> findAll() {
        List<Book> books = bookRepository.findAll();

        if (books.isEmpty()) {
            throw new RuntimeException("No books found in the database");
        }

        return books;
    }

    public Book findById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Book not found with id " + id));
    }

    public Book create(BookRequest request) {
        if (bookRepository.existsByIsbn(request.isbn())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "A book with this ISBN already exists");
        }
        Book book = new Book(
                request.title(),
                request.author(),
                request.isbn(),
                request.category(),
                request.quantity()
        );
        return bookRepository.save(book);
    }

    public Book update(Long id, BookRequest request) {
        Book book = findById(id);
        book.setTitle(request.title());
        book.setAuthor(request.author());
        book.setIsbn(request.isbn());
        book.setCategory(request.category());
        book.setQuantity(request.quantity());
        return bookRepository.save(book);
    }

    public void delete(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Book not found with id " + id);
        }
        bookRepository.deleteById(id);
    }

    public AvailabilityResponse getAvailability(Long id) {
        Book book = findById(id);
        return new AvailabilityResponse(book.getId(), book.isAvailable());
    }

    public AvailabilityResponse borrowCopy(Long id) {
        Book book = findById(id);
        if (book.getQuantity() <= 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No copy available");
        }
        book.setQuantity(book.getQuantity() - 1);
        bookRepository.save(book);
        return new AvailabilityResponse(book.getId(), book.isAvailable());
    }

    public AvailabilityResponse returnCopy(Long id) {
        Book book = findById(id);
        book.setQuantity(book.getQuantity() + 1);
        bookRepository.save(book);
        return new AvailabilityResponse(book.getId(), book.isAvailable());
    }
}
