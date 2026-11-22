package com.fintrack.transaction.infrastructure;

import com.fintrack.transaction.domain.Transaction;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TransactionRepository extends JpaRepository<Transaction,UUID>, JpaSpecificationExecutor<Transaction> {
    Optional<Transaction> findByIdAndUserId(UUID id, UUID userId);
    boolean existsByUserIdAndCategoryId(UUID userId, UUID categoryId);

    interface MoneyTotal { Transaction.Type getType(); BigDecimal getTotal(); }

    @Query("""
        select t.type as type, coalesce(sum(t.amount), 0) as total
        from Transaction t
        where t.user.id = :userId
          and t.transactionDate >= :fromDate
          and t.transactionDate < :toDate
        group by t.type
        """)
    List<MoneyTotal> totalsByType(@Param("userId") UUID userId,
                                  @Param("fromDate") LocalDate fromDate,
                                  @Param("toDate") LocalDate toDate);

    @Query("""
        select coalesce(sum(case when t.type = com.fintrack.transaction.domain.Transaction.Type.INCOME then t.amount else -t.amount end), 0)
        from Transaction t where t.user.id = :userId
        """)
    BigDecimal recordedNetBalance(@Param("userId") UUID userId);

    @Query("""
        select count(t) from Transaction t
        where t.user.id = :userId
          and t.transactionDate >= :fromDate
          and t.transactionDate < :toDate
        """)
    long countForPeriod(@Param("userId") UUID userId,
                        @Param("fromDate") LocalDate fromDate,
                        @Param("toDate") LocalDate toDate);

    interface CategoryExpense { UUID getCategoryId(); String getCategoryName(); String getCategoryColor(); BigDecimal getTotal(); }

    @Query("""
        select c.id as categoryId, c.name as categoryName, c.color as categoryColor,
               sum(t.amount) as total
        from Transaction t join t.category c
        where t.user.id = :userId
          and t.type = com.fintrack.transaction.domain.Transaction.Type.EXPENSE
          and t.transactionDate >= :fromDate
          and t.transactionDate < :toDate
        group by c.id, c.name, c.color
        order by sum(t.amount) desc
        """)
    List<CategoryExpense> expenseBreakdown(@Param("userId") UUID userId,
                                           @Param("fromDate") LocalDate fromDate,
                                           @Param("toDate") LocalDate toDate);

    @Query("""
        select c.id as categoryId, c.name as categoryName, c.color as categoryColor,
               sum(t.amount) as total
        from Transaction t join t.category c
        where t.user.id = :userId
          and t.type = :type
          and t.transactionDate >= :fromDate
          and t.transactionDate < :toDate
        group by c.id, c.name, c.color
        order by sum(t.amount) desc
        """)
    List<CategoryExpense> categoryBreakdown(@Param("userId") UUID userId,
                                            @Param("type") Transaction.Type type,
                                            @Param("fromDate") LocalDate fromDate,
                                            @Param("toDate") LocalDate toDate);

    interface DatedTotal {
        LocalDate getDate();
        Transaction.Type getType();
        BigDecimal getTotal();
    }

    @Query("""
        select t.transactionDate as date, t.type as type, sum(t.amount) as total
        from Transaction t
        where t.user.id = :userId
          and t.transactionDate >= :fromDate
          and t.transactionDate < :toDate
        group by t.transactionDate, t.type
        order by t.transactionDate
        """)
    List<DatedTotal> totalsByDate(@Param("userId") UUID userId,
                                  @Param("fromDate") LocalDate fromDate,
                                  @Param("toDate") LocalDate toDate);

    Page<Transaction> findByUserIdOrderByTransactionDateDescCreatedAtDesc(UUID userId, Pageable pageable);
    Page<Transaction> findByUserIdAndTransactionDateBetween(UUID userId,LocalDate fromDate,LocalDate toDate,Pageable pageable);

    @Query("""
        select t from Transaction t
        where t.user.id = :userId
          and t.type = com.fintrack.transaction.domain.Transaction.Type.EXPENSE
          and t.transactionDate >= :fromDate
          and t.transactionDate <= :toDate
        order by t.amount desc
        """)
    List<Transaction> highestExpenseTransactions(@Param("userId") UUID userId,
                                                  @Param("fromDate") LocalDate fromDate,
                                                  @Param("toDate") LocalDate toDate,
                                                  Pageable pageable);

    @Query("""
        select coalesce(sum(t.amount),0) from Transaction t
        where t.user.id=:userId
          and t.type=com.fintrack.transaction.domain.Transaction.Type.EXPENSE
          and t.transactionDate>=:fromDate
          and t.transactionDate<:toDate
        """)
    BigDecimal spendingTotal(@Param("userId") UUID userId,@Param("fromDate") LocalDate fromDate,@Param("toDate") LocalDate toDate);

    @Query("""
        select coalesce(sum(t.amount),0) from Transaction t
        where t.user.id=:userId
          and t.type=com.fintrack.transaction.domain.Transaction.Type.EXPENSE
          and t.category.id=:categoryId
          and t.transactionDate>=:fromDate
          and t.transactionDate<:toDate
        """)
    BigDecimal categorySpending(@Param("userId") UUID userId,@Param("categoryId") UUID categoryId,
                                @Param("fromDate") LocalDate fromDate,@Param("toDate") LocalDate toDate);
}
