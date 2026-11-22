package com.fintrack.savings.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "savings_contributions")
public class SavingsContribution {
    public enum Type { ADD, WITHDRAW }
    @Id private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "savings_goal_id", nullable = false)
    private SavingsGoal goal;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private Type type;
    @Column(nullable = false, precision = 19, scale = 2) private BigDecimal amount;
    @Column(length = 500) private String note;
    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt;
    protected SavingsContribution() {}
    public SavingsContribution(SavingsGoal goal, Type type, BigDecimal amount, String note) {
        this.id = UUID.randomUUID(); this.goal = goal; this.type = type; this.amount = amount; this.note = note;
    }
    @PrePersist void timestamp() { createdAt = Instant.now(); }
    public UUID getId() { return id; } public Type getType() { return type; }
    public BigDecimal getAmount() { return amount; } public String getNote() { return note; }
    public Instant getCreatedAt() { return createdAt; }
}
