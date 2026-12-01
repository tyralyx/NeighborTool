package com.dailylife.neighbortool.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Entity
@Table(name = "loan_agreements")
public class LoanAgreement {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(name = "loan_code", nullable = false, unique = true, length = 50)
    private String loanCode;

    @Column(name = "tool_code", nullable = false, length = 50)
    private String toolCode;

    @Column(name = "owner_handle", nullable = false, length = 80)
    private String ownerHandle;

    @Column(name = "borrower_handle", nullable = false, length = 80)
    private String borrowerHandle;

    @Column(name = "rental_days", nullable = false)
    private int rentalDays;

    @Column(name = "due_at", nullable = false)
    private Instant dueAt;

    @Column(name = "rental_fee_charged", nullable = false, precision = 12, scale = 2)
    private BigDecimal rentalFeeCharged;

    @Column(name = "deposit_held", nullable = false, precision = 12, scale = 2)
    private BigDecimal depositHeld;

    @Column(name = "late_fee_charged", nullable = false, precision = 12, scale = 2)
    private BigDecimal lateFeeCharged;

    @Column(name = "deposit_refunded", nullable = false, precision = 12, scale = 2)
    private BigDecimal depositRefunded;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private LoanStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "returned_at")
    private Instant returnedAt;

    protected LoanAgreement() {
    }

    public LoanAgreement(
            UUID id,
            String loanCode,
            String toolCode,
            String ownerHandle,
            String borrowerHandle,
            int rentalDays,
            BigDecimal rentalFeeCharged,
            BigDecimal depositHeld
    ) {
        this.id = id;
        this.loanCode = loanCode;
        this.toolCode = toolCode;
        this.ownerHandle = ownerHandle;
        this.borrowerHandle = borrowerHandle;
        this.rentalDays = rentalDays;
        Instant now = Instant.now();
        this.createdAt = now;
        this.dueAt = now.plus(rentalDays, ChronoUnit.DAYS);
        this.rentalFeeCharged = rentalFeeCharged.setScale(2, RoundingMode.HALF_UP);
        this.depositHeld = depositHeld.setScale(2, RoundingMode.HALF_UP);
        this.lateFeeCharged = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        this.depositRefunded = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        this.status = LoanStatus.ACTIVE;
    }

    public void settleReturn(BigDecimal lateFee, BigDecimal refundAmount, Instant returnTime) {
        if (this.status != LoanStatus.ACTIVE) {
            throw new IllegalStateException("Loan " + loanCode + " is already in status: " + status);
        }
        this.lateFeeCharged = lateFee.setScale(2, RoundingMode.HALF_UP);
        this.depositRefunded = refundAmount.setScale(2, RoundingMode.HALF_UP);
        this.returnedAt = returnTime;
        this.status = LoanStatus.RETURNED;
    }

    public UUID getId() { return id; }
    public String getLoanCode() { return loanCode; }
    public String getToolCode() { return toolCode; }
    public String getOwnerHandle() { return ownerHandle; }
    public String getBorrowerHandle() { return borrowerHandle; }
    public int getRentalDays() { return rentalDays; }
    public Instant getDueAt() { return dueAt; }
    public BigDecimal getRentalFeeCharged() { return rentalFeeCharged; }
    public BigDecimal getDepositHeld() { return depositHeld; }
    public BigDecimal getLateFeeCharged() { return lateFeeCharged; }
    public BigDecimal getDepositRefunded() { return depositRefunded; }
    public LoanStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getReturnedAt() { return returnedAt; }
}