package com.library.loan_service.services;

import com.library.loan_service.DTOs.AvailabilityResponse;
import com.library.loan_service.DTOs.BookDto;
import com.library.loan_service.client.BookClient;
import com.library.loan_service.entities.Loan;
import com.library.loan_service.entities.LoanStatus;
import com.library.loan_service.messaging.LoanEvent;
import com.library.loan_service.messaging.LoanEventPublisher;
import com.library.loan_service.messaging.RabbitMQConfig;
import com.library.loan_service.repositories.LoanRepository;
import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class LoanService {
    private static final int MAX_ACTIVE_LOANS = 3;
    private static final int LOAN_DURATION_DAYS = 14;

    private final LoanRepository loanRepository;
    private final BookClient bookClient;
    private final LoanEventPublisher eventPublisher;

    public LoanService(LoanRepository loanRepository, BookClient bookClient,
                       LoanEventPublisher eventPublisher) {
        this.loanRepository = loanRepository;
        this.bookClient = bookClient;
        this.eventPublisher = eventPublisher;
    }

    public Loan borrow(Long bookId, String username) {
        if (loanRepository.countByUsernameAndStatus(username, LoanStatus.ACTIVE) >= MAX_ACTIVE_LOANS) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "You already have " + MAX_ACTIVE_LOANS + " active loans");
        }
        if (loanRepository.existsByUsernameAndBookIdAndStatus(username, bookId, LoanStatus.ACTIVE)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "You already borrowed this book");
        }
        BookDto book;
        AvailabilityResponse availability;
        try {
            book = bookClient.getBook(bookId);
            availability = bookClient.getAvailability(bookId);
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found with id " + bookId);
        }

        if (!availability.available()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Book is not available");
        }
        try {
            bookClient.borrow(bookId);
        } catch (FeignException.Conflict e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Book is not available");
        }

        LocalDate today = LocalDate.now();
        Loan loan = new Loan(username, bookId, book.title(), today, today.plusDays(LOAN_DURATION_DAYS));
        Loan saved = loanRepository.save(loan);
        publishEvent(RabbitMQConfig.KEY_CREATED, "LOAN_CREATED", saved);
        return saved;


    }

    public Loan returnLoan(Long loanId, String username) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Loan not found with id " + loanId));

        if (!loan.getUsername().equals(username)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This loan is not yours");
        }
        if (loan.getStatus() == LoanStatus.RETURNED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Loan already returned");
        }

        loan.setStatus(LoanStatus.RETURNED);
        loan.setReturnDate(LocalDate.now());
        Loan saved = loanRepository.save(loan);

        bookClient.giveBack(loan.getBookId());
        publishEvent(RabbitMQConfig.KEY_RETURNED, "LOAN_RETURNED", saved);
        return saved;
    }

    public List<Loan> findByUsername(String username) {
        return loanRepository.findByUsername(username);
    }

    public List<Loan> findAll() {
        return loanRepository.findAll();
    }

    private void publishEvent(String routingKey, String type, Loan loan) {
        try {
            eventPublisher.publish(routingKey, new LoanEvent(
                    loan.getId(), loan.getUsername(), loan.getBookTitle(),
                    loan.getLoanDate(), loan.getDueDate(), type));
        } catch (Exception e) {
            System.err.println("Could not publish " + type + " event: " + e.getMessage());
        }
    }
}

