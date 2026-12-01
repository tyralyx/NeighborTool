package com.dailylife.neighbortool.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "tools")
public class ToolItem {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(name = "tool_code", nullable = false, unique = true, length = 50)
    private String toolCode;

    @Column(name = "owner_handle", nullable = false, length = 80)
    private String ownerHandle;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 60)
    private String category;

    @Column(name = "condition_notes", nullable = false, length = 255)
    private String conditionNotes;

    @Column(name = "daily_fee", nullable = false, precision = 12, scale = 2)
    private BigDecimal dailyFee;

    @Column(name = "deposit_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal depositAmount;

    @Column(name = "late_fee_per_day", nullable = false, precision = 12, scale = 2)
    private BigDecimal lateFeePerDay;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private ToolStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected ToolItem() {
    }

    public ToolItem(
            UUID id,
            String toolCode,
            String ownerHandle,
            String name,
            String category,
            String conditionNotes,
            BigDecimal dailyFee,
            BigDecimal depositAmount,
            BigDecimal lateFeePerDay
    ) {
        this.id = id;
        this.toolCode = toolCode.trim().toUpperCase();
        this.ownerHandle = ownerHandle.trim().toLowerCase();
        this.name = name.trim();
        this.category = category.trim();
        this.conditionNotes = conditionNotes.trim();
        this.dailyFee = dailyFee.setScale(2, RoundingMode.HALF_UP);
        this.depositAmount = depositAmount.setScale(2, RoundingMode.HALF_UP);
        this.lateFeePerDay = lateFeePerDay.setScale(2, RoundingMode.HALF_UP);
        this.status = ToolStatus.AVAILABLE;
        this.createdAt = Instant.now();
    }

    public void checkout() {
        if (this.status != ToolStatus.AVAILABLE) {
            throw new IllegalStateException("Tool '" + toolCode + "' is currently not AVAILABLE (status: " + status + ")");
        }
        this.status = ToolStatus.ON_LOAN;
    }

    public void markReturned(String updatedConditionNotes) {
        if (this.status != ToolStatus.ON_LOAN) {
            throw new IllegalStateException("Tool '" + toolCode + "' is not ON_LOAN");
        }
        if (updatedConditionNotes != null && !updatedConditionNotes.isBlank()) {
            this.conditionNotes = updatedConditionNotes.trim();
        }
        this.status = ToolStatus.AVAILABLE;
    }

    public UUID getId() { return id; }
    public String getToolCode() { return toolCode; }
    public String getOwnerHandle() { return ownerHandle; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getConditionNotes() { return conditionNotes; }
    public BigDecimal getDailyFee() { return dailyFee; }
    public BigDecimal getDepositAmount() { return depositAmount; }
    public BigDecimal getLateFeePerDay() { return lateFeePerDay; }
    public ToolStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}