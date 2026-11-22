package com.fintrack.recurring.infrastructure;
import com.fintrack.recurring.domain.RecurringOccurrence;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface RecurringOccurrenceRepository extends JpaRepository<RecurringOccurrence,UUID>{
    Page<RecurringOccurrence> findByRecurringTransactionIdOrderByScheduledDateDesc(UUID id,Pageable pageable);
    boolean existsByRecurringTransactionIdAndScheduledDate(UUID id,java.time.LocalDate date);
    boolean existsByRecurringTransactionId(UUID id);
}
