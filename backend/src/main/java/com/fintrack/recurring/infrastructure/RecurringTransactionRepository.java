package com.fintrack.recurring.infrastructure;
import com.fintrack.recurring.domain.RecurringTransaction;
import java.time.LocalDate;
import java.util.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface RecurringTransactionRepository extends JpaRepository<RecurringTransaction,UUID>{
    Optional<RecurringTransaction> findByIdAndUserId(UUID id,UUID userId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from RecurringTransaction r where r.id=:id and r.user.id=:userId")
    Optional<RecurringTransaction> findForUpdate(@Param("id") UUID id,@Param("userId") UUID userId);
    @Query("select r from RecurringTransaction r where r.active=true and r.nextExecutionDate<=:date order by r.nextExecutionDate")
    List<RecurringTransaction> findDue(@Param("date") LocalDate date, org.springframework.data.domain.Pageable pageable);
    List<RecurringTransaction> findByUserIdOrderByNextExecutionDateAsc(UUID userId);
}
