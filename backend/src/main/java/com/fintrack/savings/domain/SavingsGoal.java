package com.fintrack.savings.domain;

import com.fintrack.user.domain.AppUser;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "savings_goals")
public class SavingsGoal {
    public enum Status { ACTIVE, PAUSED, COMPLETED, ARCHIVED }

    @Id private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;
    @Column(nullable = false, length = 200) private String name;
    @Column(length = 1000) private String description;
    @Column(name = "target_amount", nullable = false, precision = 19, scale = 2) private BigDecimal targetAmount;
    @Column(name = "current_amount", nullable = false, precision = 19, scale = 2) private BigDecimal currentAmount;
    @Column(name = "target_date") private LocalDate targetDate;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private Status status;
    @Version @Column(nullable = false) private long version;
    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    protected SavingsGoal() {}
    public SavingsGoal(AppUser user, String name, String description, BigDecimal targetAmount, LocalDate targetDate) {
        this.id = UUID.randomUUID(); this.user = user; this.name = name; this.description = description;
        this.targetAmount = targetAmount; this.currentAmount = BigDecimal.ZERO.setScale(2); this.targetDate = targetDate;
        this.status = Status.ACTIVE;
    }
    @PrePersist void timestamps() { createdAt = Instant.now(); updatedAt = createdAt; }
    @PreUpdate void updateTimestamp() { updatedAt = Instant.now(); }
    public UUID getId() { return id; } public AppUser getUser() { return user; }
    public String getName() { return name; } public String getDescription() { return description; }
    public BigDecimal getTargetAmount() { return targetAmount; } public BigDecimal getCurrentAmount() { return currentAmount; }
    public LocalDate getTargetDate() { return targetDate; } public Status getStatus() { return status; }
    public void update(String name, String description, BigDecimal targetAmount, LocalDate targetDate) {
        this.name = name; this.description = description; this.targetAmount = targetAmount; this.targetDate = targetDate;
        if (currentAmount.compareTo(targetAmount) >= 0) status = Status.COMPLETED;
    }
    public void pause() { if (status == Status.ACTIVE) status = Status.PAUSED; }
    public void resume() { if (status == Status.PAUSED) status = Status.ACTIVE; }
    public void archive() { status = Status.ARCHIVED; }
    public void apply(BigDecimal delta, boolean add) {
        currentAmount = add ? currentAmount.add(delta) : currentAmount.subtract(delta);
        if (currentAmount.compareTo(targetAmount) >= 0) status = Status.COMPLETED;
        else if (status == Status.COMPLETED) status = Status.ACTIVE;
    }
}
