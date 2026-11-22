package com.fintrack.recurring.domain;

import com.fintrack.transaction.domain.Transaction;
import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name="recurring_transaction_occurrences")
public class RecurringOccurrence {
    @Id private UUID id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="recurring_transaction_id",nullable=false) private RecurringTransaction recurringTransaction;
    @Column(name="scheduled_date",nullable=false) private LocalDate scheduledDate;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="transaction_id") private Transaction transaction;
    @Column(nullable=false) private boolean skipped;
    @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
    protected RecurringOccurrence(){}
    public RecurringOccurrence(RecurringTransaction definition,LocalDate date,Transaction transaction,boolean skipped){id=UUID.randomUUID();this.recurringTransaction=definition;this.scheduledDate=date;this.transaction=transaction;this.skipped=skipped;}
    @PrePersist void timestamp(){createdAt=Instant.now();}
    public UUID getId(){return id;} public LocalDate getScheduledDate(){return scheduledDate;} public Transaction getTransaction(){return transaction;}
    public boolean isSkipped(){return skipped;} public Instant getCreatedAt(){return createdAt;}
}
