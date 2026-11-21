package com.fintrack.transaction.domain;

import com.fintrack.category.domain.Category;
import com.fintrack.user.domain.AppUser;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.UUID;

@Entity
@Table(name="transactions")
public class Transaction {
    public enum Type { INCOME, EXPENSE }
    @Id private UUID id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="user_id",nullable=false) private AppUser user;
    @ManyToOne(fetch=FetchType.LAZY,optional=false)
    @JoinColumn(name="category_id",nullable=false)
    private Category category;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private Type type;
    @Column(nullable=false,precision=19,scale=2) private BigDecimal amount;
    @Column(nullable=false,length=500) private String description;
    @Column(columnDefinition="text") private String notes;
    @Column(name="transaction_date",nullable=false) private LocalDate transactionDate;
    @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
    @Column(name="updated_at",nullable=false) private Instant updatedAt;
    protected Transaction(){}
    public Transaction(AppUser user,Category category,Type type,BigDecimal amount,String description,String notes,LocalDate date){
        id=UUID.randomUUID();this.user=user;this.category=category;this.type=type;this.amount=amount;
        this.description=description;this.notes=notes;this.transactionDate=date;
    }
    @PrePersist void timestamps(){createdAt=Instant.now();updatedAt=createdAt;}
    @PreUpdate void updateTimestamp(){updatedAt=Instant.now();}
    public UUID getId(){return id;} public AppUser getUser(){return user;} public Category getCategory(){return category;}
    public Type getType(){return type;} public BigDecimal getAmount(){return amount;} public String getDescription(){return description;}
    public String getNotes(){return notes;} public LocalDate getTransactionDate(){return transactionDate;}
    public void update(Category category,Type type,BigDecimal amount,String description,String notes,LocalDate date){
        this.category=category;this.type=type;this.amount=amount;this.description=description;this.notes=notes;this.transactionDate=date;
    }
}
