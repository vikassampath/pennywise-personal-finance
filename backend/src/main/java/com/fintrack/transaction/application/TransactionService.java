package com.fintrack.transaction.application;

import com.fintrack.category.domain.Category;
import com.fintrack.category.infrastructure.CategoryRepository;
import com.fintrack.transaction.api.TransactionDtos.*;
import com.fintrack.transaction.domain.Transaction;
import com.fintrack.transaction.infrastructure.TransactionRepository;
import com.fintrack.user.domain.AppUser;
import com.fintrack.user.infrastructure.AppUserRepository;
import jakarta.persistence.criteria.Predicate;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.ApplicationEventPublisher;
import com.fintrack.budget.application.BudgetPeriodChangedEvent;
import com.fintrack.budget.application.BudgetService;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TransactionService {
    private final TransactionRepository transactions;
    private final CategoryRepository categories;
    private final AppUserRepository users;
    private final ApplicationEventPublisher events;
    private final BudgetService budgets;
    public TransactionService(TransactionRepository transactions,CategoryRepository categories,AppUserRepository users,
                              ApplicationEventPublisher events,BudgetService budgets){
        this.transactions=transactions;this.categories=categories;this.users=users;this.events=events;this.budgets=budgets;
    }
    @Transactional
    public TransactionResponse create(UUID userId,CreateTransactionRequest request){
        return toResponse(createEntity(userId, request));
    }

    @Transactional
    public Transaction createEntity(UUID userId,CreateTransactionRequest request){
        AppUser user=users.findById(userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid session"));
        Category category=validateCategory(userId,request.categoryId(),request.type());
        if(request.amount().compareTo(java.math.BigDecimal.ZERO)<=0)
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,"Amount must be positive");
        Transaction transaction=new Transaction(user,category,request.type(),request.amount().setScale(2,RoundingMode.HALF_UP),
            request.description().trim(),request.notes(),request.transactionDate());
        Transaction saved=transactions.save(transaction);
        publishPeriod(request.type(),userId,request.transactionDate());
        return saved;
    }

    public TransactionResponse createRecurring(UUID userId, CreateTransactionRequest request) {
        return create(userId, request);
    }
    @Transactional(readOnly=true)
    public TransactionResponse get(UUID userId,UUID id){
        return toResponse(transactions.findByIdAndUserId(id,userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Transaction not found")));
    }
    @Transactional
    public TransactionResponse update(UUID userId,UUID id,UpdateTransactionRequest request){
        Transaction transaction=transactions.findByIdAndUserId(id,userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Transaction not found"));
        LocalDate oldDate=transaction.getTransactionDate();
        Transaction.Type oldType=transaction.getType();
        Category category=validateCategory(userId,request.categoryId(),request.type());
        if(request.amount().compareTo(java.math.BigDecimal.ZERO)<=0)
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,"Amount must be positive");
        transaction.update(category,request.type(),request.amount().setScale(2,RoundingMode.HALF_UP),
            request.description().trim(),request.notes(),request.transactionDate());
        if(oldType==Transaction.Type.EXPENSE)publishPeriod(oldType,userId,oldDate);
        if(request.type()==Transaction.Type.EXPENSE)publishPeriod(request.type(),userId,request.transactionDate());
        return toResponse(transaction);
    }
    @Transactional
    public void delete(UUID userId,UUID id){
        Transaction transaction=transactions.findByIdAndUserId(id,userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Transaction not found"));
        LocalDate date=transaction.getTransactionDate();
        Transaction.Type type=transaction.getType();
        transactions.delete(transaction);
        publishPeriod(type,userId,date);
    }
    @Transactional(readOnly=true)
    public PageResponse<TransactionResponse> list(UUID userId,int page,int size,String sort,String direction,
        Transaction.Type transactionType,UUID categoryId,LocalDate fromDate,LocalDate toDate,String search){
        if(fromDate!=null && toDate!=null && fromDate.isAfter(toDate))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid date range");
        size=Math.min(Math.max(size,1),100);page=Math.max(page,0);
        Map<String,String> fields=Map.of("transactionDate","transactionDate","amount","amount","description","description","createdAt","createdAt");
        String property=fields.getOrDefault(sort,"transactionDate");
        Sort sortSpec=direction.equalsIgnoreCase("asc")?Sort.by(property).ascending():Sort.by(property).descending();
        Specification<Transaction> spec=(root,query,builder)->{
            List<Predicate> predicates=new ArrayList<>();
            predicates.add(builder.equal(root.get("user").get("id"),userId));
            if(transactionType!=null) predicates.add(builder.equal(root.get("type"),transactionType));
            if(categoryId!=null) predicates.add(builder.equal(root.get("category").get("id"),categoryId));
            if(fromDate!=null) predicates.add(builder.greaterThanOrEqualTo(root.get("transactionDate"),fromDate));
            if(toDate!=null) predicates.add(builder.lessThanOrEqualTo(root.get("transactionDate"),toDate));
            if(search!=null&&!search.isBlank()) predicates.add(builder.like(builder.lower(root.get("description")), "%"+search.trim().toLowerCase(java.util.Locale.ROOT).replace("%","\\%")+"%"));
            return builder.and(predicates.toArray(Predicate[]::new));
        };
        Page<Transaction> result=transactions.findAll(spec,PageRequest.of(page,size,sortSpec));
        var content=result.getContent().stream().map(this::toResponse).toList();
        return new PageResponse<>(content,result.getNumber(),result.getSize(),result.getTotalElements(),result.getTotalPages(),result.isFirst(),result.isLast());
    }
    private Category validateCategory(UUID userId,UUID categoryId,Transaction.Type type){
        Category category=categories.findByIdAndUserId(categoryId,userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Category not found"));
        if(!category.isActive()) throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,"Category is inactive");
        if(category.getType().name().equals(type.name())==false)
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,"Category type does not match transaction type");
        return category;
    }
    private void publishPeriod(Transaction.Type type,UUID userId,LocalDate date){
        if(type==Transaction.Type.EXPENSE){
            if(events!=null)events.publishEvent(new BudgetPeriodChangedEvent(userId,date.withDayOfMonth(1)));
            if(budgets!=null)budgets.evaluatePeriod(userId,date.withDayOfMonth(1));
        }
    }
    private TransactionResponse toResponse(Transaction transaction){
        return new TransactionResponse(transaction.getId(),transaction.getType(),transaction.getAmount().toPlainString(),
            transaction.getCategory().getId(),transaction.getCategory().getName(),transaction.getDescription(),transaction.getNotes(),transaction.getTransactionDate());
    }
}
