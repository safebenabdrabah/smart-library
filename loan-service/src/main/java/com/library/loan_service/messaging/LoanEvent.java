package com.library.loan_service.messaging;

import java.time.LocalDate;

public record LoanEvent(
        Long loanId,
        String username,
        String bookTitle,
        LocalDate loanDate,
        LocalDate dueDate,
        String type          // LOAN_CREATED or LOAN_RETURNED
) {}
