package com.fintrack.notification.domain;

import com.fintrack.budget.domain.Budget;
import com.fintrack.user.domain.AppUser;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="budget_alerts")
public class BudgetAlert {
    public enum Type { WARNING_80, EXCEEDED_100 }
    @Id private UUID id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="user_id") private AppUser user;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="budget_id") private Budget budget;
    @Enumerated(EnumType.STRING) @Column(name="alert_type",nullable=false,length=20) private Type type;
    @Column(nullable=false,length=500) private String message;
    @Column(name="read",nullable=false) private boolean read;
    @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
    @Column(name="updated_at",nullable=false) private Instant updatedAt;
    protected BudgetAlert(){}
    public BudgetAlert(AppUser user,Budget budget,Type type,String message){id=UUID.randomUUID();this.user=user;this.budget=budget;this.type=type;this.message=message;}
    @PrePersist void timestamps(){createdAt=Instant.now();updatedAt=createdAt;}
    @PreUpdate void updateTimestamp(){updatedAt=Instant.now();}
    public UUID getId(){return id;} public UUID getUserId(){return user.getId();} public UUID getBudgetId(){return budget.getId();}
    public Type getType(){return type;} public String getMessage(){return message;} public boolean isRead(){return read;}
    public Instant getCreatedAt(){return createdAt;} public void markRead(){read=true;}
}
