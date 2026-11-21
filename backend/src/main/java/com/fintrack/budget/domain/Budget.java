package com.fintrack.budget.domain;

import com.fintrack.category.domain.Category;
import com.fintrack.user.domain.AppUser;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.UUID;

@Entity
@Table(name="budgets")
public class Budget {
    @Id private UUID id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="user_id",nullable=false) private AppUser user;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="category_id") private Category category;
    @Column(nullable=false,precision=19,scale=2,name="amount_limit") private BigDecimal amountLimit;
    @Column(nullable=false) private LocalDate month;
    @Column(nullable=false,length=3) private String currency="INR";
    @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
    @Column(name="updated_at",nullable=false) private Instant updatedAt;
    protected Budget(){}
    public Budget(AppUser user,Category category,BigDecimal amountLimit,LocalDate month){
        id=UUID.randomUUID();this.user=user;this.category=category;this.amountLimit=amountLimit;
        this.month=month.withDayOfMonth(1);currency="INR";
    }
    @PrePersist void timestamps(){createdAt=Instant.now();updatedAt=createdAt;}
    @PreUpdate void updateTimestamp(){updatedAt=Instant.now();}
    public UUID getId(){return id;} public AppUser getUser(){return user;} public Category getCategory(){return category;}
    public BigDecimal getAmountLimit(){return amountLimit;} public LocalDate getMonth(){return month;} public String getCurrency(){return currency;}
    public void update(Category category,BigDecimal amountLimit,LocalDate month){this.category=category;this.amountLimit=amountLimit;this.month=month.withDayOfMonth(1);}
}
