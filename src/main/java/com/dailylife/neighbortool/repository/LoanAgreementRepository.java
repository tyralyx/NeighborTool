package com.dailylife.neighbortool.repository;

import com.dailylife.neighbortool.domain.LoanAgreement;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoanAgreementRepository extends JpaRepository<LoanAgreement, UUID> {

    Optional<LoanAgreement> findByLoanCode(String loanCode);

    List<LoanAgreement> findAllByBorrowerHandleOrderByCreatedAtDesc(String borrowerHandle);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT l FROM LoanAgreement l WHERE l.loanCode = :loanCode")
    Optional<LoanAgreement> findByLoanCodeForUpdate(@Param("loanCode") String loanCode);
}