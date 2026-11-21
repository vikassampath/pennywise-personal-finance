package com.fintrack.budget.application;

import com.fintrack.budget.api.BudgetDtos.*;
import com.fintrack.budget.domain.Budget;
import com.fintrack.budget.infrastructure.BudgetRepository;
import com.fintrack.category.domain.Category;
import com.fintrack.category.infrastructure.CategoryRepository;
import com.fintrack.notification.domain.BudgetAlert;
import com.fintrack.notification.infrastructure.BudgetAlertRepository;
import com.fintrack.transaction.infrastructure.TransactionRepository;
import com.fintrack.user.domain.AppUser;
import com.fintrack.user.infrastructure.AppUserRepository;
import java.math.*;
import java.time.*;
import java.util.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BudgetService {
    public enum Status { ON_TRACK, WARNING, EXCEEDED }
    private static final BigDecimal ZERO=BigDecimal.ZERO.setScale(2);
    private final BudgetRepository budgets;
    private final CategoryRepository categories;
    private final AppUserRepository users;
    private final TransactionRepository transactions;
    private final BudgetAlertRepository alerts;
    public BudgetService(BudgetRepository budgets,CategoryRepository categories,AppUserRepository users,
                         TransactionRepository transactions,BudgetAlertRepository alerts){
        this.budgets=budgets;this.categories=categories;this.users=users;this.transactions=transactions;this.alerts=alerts;
    }

    @Transactional
    public BudgetResponse create(UUID userId,CreateBudgetRequest request){
        AppUser user=users.findById(userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid session"));
        Category category=categoryFor(userId,request.categoryId());
        LocalDate month=LocalDate.of(request.year(),request.month(),1);
        if(category==null){
            if(budgets.findByUserIdAndMonthAndCategoryIsNull(userId,month).isPresent())
                throw new ResponseStatusException(HttpStatus.CONFLICT,"Overall budget already exists");
        }else if(budgets.findByUserIdAndMonthAndCategoryId(userId,month,category.getId()).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Category budget already exists");
        Budget budget=budgets.save(new Budget(user,category,money(request.amountLimit()),month));
        evaluateBudget(user,budget);
        return toResponse(userId,budget);
    }

    @Transactional
    public BudgetResponse update(UUID userId,UUID id,UpdateBudgetRequest request){
        Budget budget=budgets.findByIdAndUserId(id,userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Budget not found"));
        Category category=categoryFor(userId,request.categoryId());
        LocalDate month=LocalDate.of(request.year(),request.month(),1);
        if(category==null){
            var duplicate=budgets.findByUserIdAndMonthAndCategoryIsNull(userId,month);
            if(duplicate.isPresent()&&!duplicate.get().getId().equals(id)) throw new ResponseStatusException(HttpStatus.CONFLICT,"Overall budget already exists");
        }else{
            var duplicate=budgets.findByUserIdAndMonthAndCategoryId(userId,month,category.getId());
            if(duplicate.isPresent()&&!duplicate.get().getId().equals(id)) throw new ResponseStatusException(HttpStatus.CONFLICT,"Category budget already exists");
        }
        budget.update(category,money(request.amountLimit()),month);
        evaluateBudget(budget.getUser(),budget);
        return toResponse(userId,budget);
    }

    @Transactional(readOnly=true)
    public BudgetResponse get(UUID userId,UUID id){
        Budget budget=budgets.findByIdAndUserId(id,userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Budget not found"));
        return toResponse(userId,budget);
    }

    @Transactional(readOnly=true)
    public List<BudgetResponse> list(UUID userId,Integer year,Integer month,UUID categoryId,String budgetType){
        List<Budget> result=year!=null&&month!=null?budgets.findByUserIdAndMonth(userId,LocalDate.of(year,month,1)):budgets.findByUserId(userId);
        if(categoryId!=null) result=result.stream().filter(b->b.getCategory()!=null&&b.getCategory().getId().equals(categoryId)).toList();
        if(budgetType!=null){
            if(budgetType.equalsIgnoreCase("OVERALL")) result=result.stream().filter(b->b.getCategory()==null).toList();
            else if(budgetType.equalsIgnoreCase("CATEGORY")) result=result.stream().filter(b->b.getCategory()!=null).toList();
        }
        return result.stream().map(b->toResponse(userId,b)).toList();
    }

    @Transactional
    public void delete(UUID userId,UUID id){
        Budget budget=budgets.findByIdAndUserId(id,userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Budget not found"));
        budgets.delete(budget);
    }

    @Transactional(readOnly=true)
    public BudgetSummary summary(UUID userId,int year,int month){
        LocalDate from=LocalDate.of(year,month,1),to=from.plusMonths(1);
        BigDecimal total=money(transactions.spendingTotal(userId,from,to));
        Budget overall=budgets.findByUserIdAndMonthAndCategoryIsNull(userId,from).orElse(null);
        BigDecimal limit=overall==null?ZERO:money(overall.getAmountLimit());
        BigDecimal remaining=limit.subtract(total);
        BigDecimal utilization=limit.signum()==0?ZERO:total.divide(limit,4,RoundingMode.HALF_UP).multiply(new BigDecimal("100")).setScale(2,RoundingMode.HALF_UP);
        List<BudgetResponse> category=budgets.findByUserIdAndMonth(userId,from).stream().filter(b->b.getCategory()!=null).map(b->toResponse(userId,b)).toList();
        long warnings=category.stream().filter(b->"WARNING".equals(b.status())).count();
        if(overall!=null&&"WARNING".equals(calculation(userId,overall).status))warnings++;
        long exceeded=category.stream().filter(b->"EXCEEDED".equals(b.status())).count();
        if(overall!=null&&"EXCEEDED".equals(calculation(userId,overall).status))exceeded++;
        return new BudgetSummary(year,month,total.toPlainString(),limit.toPlainString(),utilization.toPlainString(),
            remaining.toPlainString(),category,warnings,exceeded);
    }

    @Transactional
    public void evaluateBudget(UUID userId,Budget budget){
        evaluateBudget(budget.getUser(),budget);
    }

    private void evaluateBudget(AppUser user,Budget budget){
        Calculation calculation=calculation(user.getId(),budget);
        if(calculation.status==Status.WARNING)
            createAlert(user,budget,BudgetAlert.Type.WARNING_80,
                "This budget has reached at least 80% utilization.");
        if(calculation.status==Status.EXCEEDED)
            createAlert(user,budget,BudgetAlert.Type.EXCEEDED_100,
                "This budget has reached or exceeded 100% utilization.");
    }

    private void createAlert(AppUser user,Budget budget,BudgetAlert.Type type,String message){
        if(alerts.existsByBudgetIdAndType(budget.getId(),type))return;
        try{alerts.save(new BudgetAlert(user,budget,type,message));}
        catch(DataIntegrityViolationException ignored){}
    }

    private Category categoryFor(UUID userId,UUID categoryId){
        if(categoryId==null)return null;
        Category category=categories.findByIdAndUserId(categoryId,userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Category not found"));
        if(!category.isActive())throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,"Category is inactive");
        if(category.getType()!=Category.Type.EXPENSE)throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,"Only expense categories support category budgets");
        return category;
    }

    private BudgetResponse toResponse(UUID userId,Budget budget){
        Calculation c=calculation(userId,budget);
        return new BudgetResponse(budget.getId(),budget.getCategory()==null?null:budget.getCategory().getId(),
            budget.getCategory()==null?null:budget.getCategory().getName(),budget.getCategory()==null?"OVERALL":"CATEGORY",
            budget.getMonth().toString(),money(budget.getAmountLimit()).toPlainString(),budget.getCurrency(),
            c.actual.toPlainString(),c.remaining.toPlainString(),c.utilization.toPlainString(),c.status.name());
    }

    private Calculation calculation(UUID userId,Budget budget){
        LocalDate from=budget.getMonth(),to=from.plusMonths(1);
        BigDecimal actual=budget.getCategory()==null?money(transactions.spendingTotal(userId,from,to)):
            money(transactions.categorySpending(userId,budget.getCategory().getId(),from,to));
        BigDecimal limit=money(budget.getAmountLimit());
        BigDecimal remaining=limit.subtract(actual);
        BigDecimal utilization=limit.signum()==0?ZERO:actual.divide(limit,4,RoundingMode.HALF_UP).multiply(new BigDecimal("100")).setScale(2,RoundingMode.HALF_UP);
        Status status=utilization.compareTo(new BigDecimal("100"))>=0?Status.EXCEEDED:
            utilization.compareTo(new BigDecimal("80"))>=0?Status.WARNING:Status.ON_TRACK;
        return new Calculation(actual,remaining,utilization,status);
    }
    private record Calculation(BigDecimal actual,BigDecimal remaining,BigDecimal utilization,Status status){}
    private static BigDecimal money(BigDecimal value){return value==null?ZERO:value.setScale(2,RoundingMode.HALF_UP);}

    @Transactional
    public void evaluatePeriod(UUID userId,LocalDate month){
        LocalDate first=month.withDayOfMonth(1);
        AppUser user=users.findById(userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid session"));
        for(Budget budget:budgets.findByUserIdAndMonth(userId,first))
            evaluateBudget(user,budget);
    }
}
