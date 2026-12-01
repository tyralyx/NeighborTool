package com.dailylife.neighbortool.service;

import com.dailylife.neighbortool.domain.*;
import com.dailylife.neighbortool.dto.*;
import com.dailylife.neighbortool.exception.ResourceNotFoundException;
import com.dailylife.neighbortool.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class NeighborToolService {

    private final NeighborRepository neighborRepository;
    private final ToolItemRepository toolItemRepository;
    private final LoanAgreementRepository loanAgreementRepository;

    public NeighborToolService(
            NeighborRepository neighborRepository,
            ToolItemRepository toolItemRepository,
            LoanAgreementRepository loanAgreementRepository
    ) {
        this.neighborRepository = neighborRepository;
        this.toolItemRepository = toolItemRepository;
        this.loanAgreementRepository = loanAgreementRepository;
    }

    @Transactional
    public Neighbor registerNeighbor(RegisterNeighborRequest req) {
        String normalizedHandle = req.handle().trim().toLowerCase();
        neighborRepository.findByHandle(normalizedHandle).ifPresent(n -> {
            throw new IllegalArgumentException("Neighbor already registered with handle @" + normalizedHandle);
        });
        Neighbor neighbor = new Neighbor(
                UUID.randomUUID(),
                normalizedHandle,
                req.fullName(),
                req.apartmentOrBlock(),
                req.initialBalance()
        );
        return neighborRepository.save(neighbor);
    }

    @Transactional
    public Neighbor addFunds(String handle, AddFundsRequest req) {
        Neighbor neighbor = neighborRepository.findByHandleForUpdate(handle.trim().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("Neighbor not found: @" + handle));
        neighbor.addFunds(req.amount());
        return neighbor;
    }

    @Transactional(readOnly = true)
    public Neighbor getNeighbor(String handle) {
        return neighborRepository.findByHandle(handle.trim().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("Neighbor not found: @" + handle));
    }

    @Transactional
    public ToolItem listTool(ListToolRequest req) {
        String code = req.toolCode().trim().toUpperCase();
        toolItemRepository.findByToolCode(code).ifPresent(t -> {
            throw new IllegalArgumentException("Tool code already exists: " + code);
        });
        neighborRepository.findByHandle(req.ownerHandle().trim().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found: @" + req.ownerHandle()));

        ToolItem tool = new ToolItem(
                UUID.randomUUID(),
                code,
                req.ownerHandle(),
                req.name(),
                req.category(),
                req.conditionNotes(),
                req.dailyFee(),
                req.depositAmount(),
                req.lateFeePerDay()
        );
        return toolItemRepository.save(tool);
    }

    @Transactional(readOnly = true)
    public List<ToolItem> listAvailableTools() {
        return toolItemRepository.findAllByStatus(ToolStatus.AVAILABLE);
    }

    @Transactional
    public LoanAgreement borrowTool(String toolCode, BorrowToolRequest req) {
        String code = toolCode.trim().toUpperCase();
        String borrowerHandle = req.borrowerHandle().trim().toLowerCase();

        ToolItem tool = toolItemRepository.findByToolCodeForUpdate(code)
                .orElseThrow(() -> new ResourceNotFoundException("Tool not found: " + code));

        if (tool.getOwnerHandle().equalsIgnoreCase(borrowerHandle)) {
            throw new IllegalArgumentException("Owner cannot borrow their own tool");
        }

        BigDecimal rentalFee = tool.getDailyFee().multiply(BigDecimal.valueOf(req.rentalDays()));
        BigDecimal upfrontTotal = rentalFee.add(tool.getDepositAmount());

        // Lock both neighbors in deterministic order to prevent deadlocks
        String firstHandle = borrowerHandle.compareTo(tool.getOwnerHandle()) < 0
                ? borrowerHandle : tool.getOwnerHandle();
        String secondHandle = firstHandle.equals(borrowerHandle)
                ? tool.getOwnerHandle() : borrowerHandle;

        Neighbor first = neighborRepository.findByHandleForUpdate(firstHandle)
                .orElseThrow(() -> new ResourceNotFoundException("Neighbor not found: @" + firstHandle));
        Neighbor second = neighborRepository.findByHandleForUpdate(secondHandle)
                .orElseThrow(() -> new ResourceNotFoundException("Neighbor not found: @" + secondHandle));

        Neighbor borrower = first.getHandle().equals(borrowerHandle) ? first : second;
        Neighbor owner = borrower == first ? second : first;

        // Borrower pays rental fee + refundable deposit upfront; owner receives rental fee
        borrower.debitFunds(upfrontTotal);
        owner.addFunds(rentalFee);
        tool.checkout();

        String loanCode = "LN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        LoanAgreement agreement = new LoanAgreement(
                UUID.randomUUID(),
                loanCode,
                tool.getToolCode(),
                owner.getHandle(),
                borrower.getHandle(),
                req.rentalDays(),
                rentalFee,
                tool.getDepositAmount()
        );
        return loanAgreementRepository.save(agreement);
    }

    @Transactional
    public LoanAgreement returnTool(String loanCode, ReturnToolRequest req) {
        String code = loanCode.trim().toUpperCase();

        LoanAgreement loan = loanAgreementRepository.findByLoanCodeForUpdate(code)
                .orElseThrow(() -> new ResourceNotFoundException("Loan agreement not found: " + code));

        ToolItem tool = toolItemRepository.findByToolCodeForUpdate(loan.getToolCode())
                .orElseThrow(() -> new ResourceNotFoundException("Tool not found: " + loan.getToolCode()));

        String firstHandle = loan.getBorrowerHandle().compareTo(loan.getOwnerHandle()) < 0
                ? loan.getBorrowerHandle() : loan.getOwnerHandle();
        String secondHandle = firstHandle.equals(loan.getBorrowerHandle())
                ? loan.getOwnerHandle() : loan.getBorrowerHandle();

        Neighbor first = neighborRepository.findByHandleForUpdate(firstHandle)
                .orElseThrow(() -> new ResourceNotFoundException("Neighbor not found: @" + firstHandle));
        Neighbor second = neighborRepository.findByHandleForUpdate(secondHandle)
                .orElseThrow(() -> new ResourceNotFoundException("Neighbor not found: @" + secondHandle));

        Neighbor borrower = first.getHandle().equals(loan.getBorrowerHandle()) ? first : second;
        Neighbor owner = borrower == first ? second : first;

        Instant now = Instant.now();
        long overdueDays = 0;
        if (now.isAfter(loan.getDueAt())) {
            long overdueHours = Duration.between(loan.getDueAt(), now).toHours();
            overdueDays = Math.max(1, (overdueHours + 23) / 24);
        }

        BigDecimal rawLateFee = tool.getLateFeePerDay().multiply(BigDecimal.valueOf(overdueDays));
        BigDecimal lateFeeCharged = rawLateFee.min(loan.getDepositHeld());
        BigDecimal refundToBorrower = loan.getDepositHeld().subtract(lateFeeCharged);

        if (refundToBorrower.compareTo(BigDecimal.ZERO) > 0) {
            borrower.addFunds(refundToBorrower);
        }
        if (lateFeeCharged.compareTo(BigDecimal.ZERO) > 0) {
            owner.addFunds(lateFeeCharged);
        }

        tool.markReturned(req != null ? req.updatedConditionNotes() : null);
        loan.settleReturn(lateFeeCharged, refundToBorrower, now);
        return loan;
    }

    @Transactional(readOnly = true)
    public List<LoanAgreement> getBorrowerLoans(String borrowerHandle) {
        return loanAgreementRepository.findAllByBorrowerHandleOrderByCreatedAtDesc(borrowerHandle.trim().toLowerCase());
    }
}