package com.dailylife.neighbortool.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "neighbors")
public class Neighbor {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(nullable = false, unique = true, length = 80)
    private String handle;

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Column(name = "apartment_or_block", nullable = false, length = 80)
    private String apartmentOrBlock;

    @Column(name = "wallet_balance", nullable = false, precision = 12, scale = 2)
    private BigDecimal walletBalance;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Neighbor() {
    }

    public Neighbor(UUID id, String handle, String fullName, String apartmentOrBlock, BigDecimal initialBalance) {
        this.id = id;
        this.handle = handle.trim().toLowerCase();
        this.fullName = fullName.trim();
        this.apartmentOrBlock = apartmentOrBlock.trim();
        this.walletBalance = initialBalance.setScale(2, RoundingMode.HALF_UP);
        this.active = true;
        this.createdAt = Instant.now();
    }

    public void addFunds(BigDecimal amount) {
        ensureActive();
        validatePositive(amount);
        this.walletBalance = this.walletBalance.add(amount.setScale(2, RoundingMode.HALF_UP));
    }

    public void debitFunds(BigDecimal amount) {
        ensureActive();
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
        BigDecimal scaled = amount.setScale(2, RoundingMode.HALF_UP);
        if (scaled.compareTo(BigDecimal.ZERO) == 0) {
            return;
        }
        if (this.walletBalance.compareTo(scaled) < 0) {
            throw new IllegalStateException("Insufficient wallet balance for @" + handle);
        }
        this.walletBalance = this.walletBalance.subtract(scaled);
    }

    private void ensureActive() {
        if (!active) {
            throw new IllegalStateException("Neighbor account is inactive: @" + handle);
        }
    }

    private void validatePositive(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
    }

    public UUID getId() { return id; }
    public String getHandle() { return handle; }
    public String getFullName() { return fullName; }
    public String getApartmentOrBlock() { return apartmentOrBlock; }
    public BigDecimal getWalletBalance() { return walletBalance; }
    public boolean isActive() { return active; }
    public Instant getCreatedAt() { return createdAt; }
}