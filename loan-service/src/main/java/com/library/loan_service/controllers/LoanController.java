package com.library.loan_service.controllers;

import com.library.loan_service.DTOs.LoanRequest;
import com.library.loan_service.entities.Loan;
import com.library.loan_service.services.LoanService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Loan borrow(@RequestBody LoanRequest request,
                       @RequestHeader("X-User-Name") String username) {
        return loanService.borrow(request.bookId(), username);
    }

    @PutMapping("/{id}/return")
    public Loan returnLoan(@PathVariable Long id,
                           @RequestHeader("X-User-Name") String username) {
        return loanService.returnLoan(id, username);
    }

    @GetMapping("/my")
    public List<Loan> myLoans(@RequestHeader("X-User-Name") String username) {
        return loanService.findByUsername(username);
    }

    @GetMapping
    public List<Loan> getAll() {
        return loanService.findAll();
    }
}
