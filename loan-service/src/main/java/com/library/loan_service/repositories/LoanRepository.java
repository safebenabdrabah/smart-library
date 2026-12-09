package com.library.loan_service.repositories;

import com.library.loan_service.entities.Loan;
import com.library.loan_service.entities.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    List<Loan> findByUsername(String username);

    long countByUsernameAndStatus(String username, LoanStatus status);

    boolean existsByUsernameAndBookIdAndStatus(String username, Long bookId, LoanStatus status);
}
