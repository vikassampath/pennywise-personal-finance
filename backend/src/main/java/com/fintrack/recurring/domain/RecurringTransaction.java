package com.fintrack.recurring.domain;

import com.fintrack.category.domain.Category;
import com.fintrack.transaction.domain.Transaction;
import com.fintrack.user.domain.AppUser;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.UUID;

@Entity
@Table(name="recurring_transactions")
public class RecurringTransaction {
    public enum Frequency { DAILY, WEEKLY, MONTHLY, YEARLY }
    @Id private UUID id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="user_id",nullable=false) private AppUser user;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="category_id",nullable=false) private Category category;
    @Column(nullable=false,length=200) private String title;
    @Column(length=1000) private String description;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private Transaction.Type type;
    @Column(nullable=false,precision=19,scale=2) private BigDecimal amount;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private Frequency frequency;
    @Column(name="recurrence_interval",nullable=false) private int recurrenceInterval;
    @Column(name="start_date",nullable=false) private LocalDate startDate;
    @Column(name="next_execution_date",nullable=false) private LocalDate nextExecutionDate;
    @Column(name="end_date") private LocalDate endDate;
    @Column(nullable=false) private boolean active=true;
    @Column(name="month_end_anchor",nullable=false) private boolean monthEndAnchor;
    @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
    @Column(name="updated_at",nullable=false) private Instant updatedAt;
    protected RecurringTransaction() {}
    public RecurringTransaction(AppUser user,Category category,String title,String description,BigDecimal amount,Transaction.Type type,
        Frequency frequency,int interval,LocalDate startDate,LocalDate endDate) {
        id=UUID.randomUUID();this.user=user;this.category=category;this.title=title;this.description=description;this.amount=amount;this.type=type;
        this.frequency=frequency;this.recurrenceInterval=interval;this.startDate=startDate;this.nextExecutionDate=startDate;this.endDate=endDate;
        this.monthEndAnchor=frequency==Frequency.MONTHLY && startDate.getDayOfMonth()==startDate.lengthOfMonth();
    }
    @PrePersist void timestamps(){createdAt=Instant.now();updatedAt=createdAt;}
    @PreUpdate void updateTimestamp(){updatedAt=Instant.now();}
    public UUID getId(){return id;} public AppUser getUser(){return user;} public Category getCategory(){return category;}
    public String getTitle(){return title;} public String getDescription(){return description;} public BigDecimal getAmount(){return amount;}
    public Transaction.Type getType(){return type;} public Frequency getFrequency(){return frequency;} public int getRecurrenceInterval(){return recurrenceInterval;}
    public LocalDate getStartDate(){return startDate;} public LocalDate getNextExecutionDate(){return nextExecutionDate;} public LocalDate getEndDate(){return endDate;}
    public boolean isMonthEndAnchor(){return monthEndAnchor;}
    public boolean isActive(){return active;} public Instant getCreatedAt(){return createdAt;}
    public void update(Category category,String title,String description,BigDecimal amount,Transaction.Type type,Frequency frequency,int interval,LocalDate start,LocalDate end){
        this.category=category;this.title=title;this.description=description;this.amount=amount;this.type=type;this.frequency=frequency;this.recurrenceInterval=interval;this.startDate=start;this.endDate=end;
        this.monthEndAnchor=frequency==Frequency.MONTHLY && start.getDayOfMonth()==start.lengthOfMonth(); this.nextExecutionDate=start;
    }
    public void pause(){active=false;} public void resume(){active=true;} public void scheduleNext(LocalDate date){nextExecutionDate=date;}
}
