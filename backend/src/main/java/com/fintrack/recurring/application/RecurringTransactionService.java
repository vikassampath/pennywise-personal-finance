package com.fintrack.recurring.application;
import com.fintrack.category.domain.Category; import com.fintrack.category.infrastructure.CategoryRepository;
import com.fintrack.recurring.api.RecurringDtos.*; import com.fintrack.recurring.domain.*;
import com.fintrack.recurring.infrastructure.*; import com.fintrack.transaction.api.TransactionDtos.CreateTransactionRequest; import com.fintrack.transaction.application.TransactionService; import com.fintrack.transaction.domain.Transaction; import com.fintrack.user.domain.AppUser; import com.fintrack.user.infrastructure.AppUserRepository;
import java.math.*; import java.time.*; import java.util.*;
import org.springframework.dao.DataIntegrityViolationException; import org.springframework.data.domain.*; import org.springframework.http.*; import org.springframework.scheduling.annotation.Scheduled; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import org.springframework.web.server.ResponseStatusException;
@Service
public class RecurringTransactionService {
 private final RecurringTransactionRepository definitions; private final RecurringOccurrenceRepository occurrences; private final CategoryRepository categories; private final AppUserRepository users; private final TransactionService transactions;
 public RecurringTransactionService(RecurringTransactionRepository d,RecurringOccurrenceRepository o,CategoryRepository c,AppUserRepository u,TransactionService t){definitions=d;occurrences=o;categories=c;users=u;transactions=t;}
 @Transactional public Response create(UUID userId,Request r){AppUser u=users.findById(userId).orElseThrow(()->error(HttpStatus.UNAUTHORIZED,"Invalid session")); validateDates(r); return response(definitions.save(new RecurringTransaction(u,category(userId,r.categoryId(),r.type()),r.title().trim(),r.description(),money(r.amount()),r.type(),r.frequency(),r.interval(),r.startDate(),r.endDate())));}
 @Transactional(readOnly=true) public List<Response> list(UUID userId){return definitions.findByUserIdOrderByNextExecutionDateAsc(userId).stream().map(this::response).toList();}
 @Transactional(readOnly=true) public Response get(UUID uid,UUID id){return response(find(uid,id));}
 @Transactional public Response update(UUID uid,UUID id,Request r){validateDates(r);RecurringTransaction d=find(uid,id);d.update(category(uid,r.categoryId(),r.type()),r.title().trim(),r.description(),money(r.amount()),r.type(),r.frequency(),r.interval(),r.startDate(),r.endDate());return response(d);}
 @Transactional public Response pause(UUID uid,UUID id){RecurringTransaction d=find(uid,id);d.pause();return response(d);}
 @Transactional public Response resume(UUID uid,UUID id){RecurringTransaction d=find(uid,id);d.resume();return response(d);}
 @Transactional public void delete(UUID uid,UUID id){
  RecurringTransaction definition=find(uid,id);
  if(occurrences.existsByRecurringTransactionId(id))
   throw error(HttpStatus.CONFLICT,"Recurring transaction with execution history cannot be deleted");
  definitions.delete(definition);
 }
 @Transactional public Response skip(UUID uid,UUID id){RecurringTransaction d=definitions.findForUpdate(id,uid).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Recurring transaction not found")); if(!d.isActive())throw error(HttpStatus.CONFLICT,"Recurring transaction is paused"); LocalDate date=d.getNextExecutionDate(); if(d.getEndDate()!=null&&date.isAfter(d.getEndDate()))throw error(HttpStatus.CONFLICT,"Recurring transaction has ended"); saveOccurrence(d,date,null,true); advance(d); return response(d);}
 @Transactional(readOnly=true) public OccurrencePage history(UUID uid,UUID id,int page,int size){find(uid,id);Page<RecurringOccurrence> p=occurrences.findByRecurringTransactionIdOrderByScheduledDateDesc(id,PageRequest.of(Math.max(0,page),Math.min(Math.max(1,size),100)));return new OccurrencePage(p.getContent().stream().map(o->new OccurrenceResponse(o.getId(),o.getScheduledDate(),o.getTransaction()==null?null:o.getTransaction().getId(),o.isSkipped(),o.getCreatedAt())).toList(),p.getNumber(),p.getSize(),p.getTotalElements(),p.getTotalPages());}
 @Scheduled(cron="0 5 0 * * *",zone="Asia/Kolkata")
 @Transactional
 public void scheduledRun(){runDue(LocalDate.now(ZoneId.of("Asia/Kolkata")));}
 @Transactional
 public void runDue(LocalDate today){for(RecurringTransaction d:definitions.findDue(today,PageRequest.of(0,100)))process(d.getUser().getId(),d.getId(),today);}
 @Transactional public void process(UUID uid,UUID id,LocalDate today){RecurringTransaction d=definitions.findForUpdate(id,uid).orElse(null);if(d==null||!d.isActive())return;int count=0;while(!d.getNextExecutionDate().isAfter(today)&&count++<100){LocalDate date=d.getNextExecutionDate();if(d.getEndDate()!=null&&date.isAfter(d.getEndDate())){d.pause();break;}if(!occurrences.existsByRecurringTransactionIdAndScheduledDate(id,date)){Transaction t=transactions.createEntity(uid,new CreateTransactionRequest(d.getType(),d.getAmount(),d.getCategory().getId(),d.getTitle(),d.getDescription(),date));saveOccurrence(d,date,t,false);}advance(d);}}
 private void saveOccurrence(RecurringTransaction d,LocalDate date,Transaction t,boolean skipped){try{occurrences.save(new RecurringOccurrence(d,date,t,skipped));}catch(DataIntegrityViolationException ignored){}}
 static LocalDate nextDate(RecurringTransaction d,LocalDate current){
  return switch(d.getFrequency()){
   case DAILY -> current.plusDays(d.getRecurrenceInterval());
   case WEEKLY -> current.plusWeeks(d.getRecurrenceInterval());
   case YEARLY -> current.plusYears(d.getRecurrenceInterval());
   case MONTHLY -> d.isMonthEndAnchor()
    ? current.plusMonths(d.getRecurrenceInterval()).withDayOfMonth(current.plusMonths(d.getRecurrenceInterval()).lengthOfMonth())
    : current.plusMonths(d.getRecurrenceInterval());
  };
 }
 private void advance(RecurringTransaction d){d.scheduleNext(nextDate(d,d.getNextExecutionDate()));}
 private Category category(UUID uid,UUID id,Transaction.Type type){Category c=categories.findByIdAndUserId(id,uid).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Category not found"));if(!c.isActive()||c.getType().name().equals(type.name())==false)throw error(HttpStatus.UNPROCESSABLE_ENTITY,"Category type does not match transaction type");return c;}
 private RecurringTransaction find(UUID uid,UUID id){return definitions.findByIdAndUserId(id,uid).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Recurring transaction not found"));}
 private Response response(RecurringTransaction d){return new Response(d.getId(),d.getTitle(),d.getDescription(),money(d.getAmount()).toPlainString(),d.getType(),d.getCategory().getId(),d.getCategory().getName(),d.getFrequency(),d.getRecurrenceInterval(),d.getStartDate(),d.getNextExecutionDate(),d.getEndDate(),d.isActive());}
 private static void validateDates(Request r){if(r.endDate()!=null&&r.endDate().isBefore(r.startDate()))throw error(HttpStatus.BAD_REQUEST,"End date cannot precede start date");}
 private static BigDecimal money(BigDecimal v){return v.setScale(2,RoundingMode.HALF_UP);} private static ResponseStatusException error(HttpStatus s,String m){return new ResponseStatusException(s,m);}
}
