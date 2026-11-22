package com.fintrack.recurring.api;
import com.fintrack.recurring.api.RecurringDtos.*;
import com.fintrack.recurring.application.RecurringTransactionService;
import java.util.*; import jakarta.validation.Valid;
import org.springframework.http.*; import org.springframework.security.core.annotation.AuthenticationPrincipal; import org.springframework.security.oauth2.jwt.Jwt; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/recurring-transactions")
public class RecurringTransactionController {
 private final RecurringTransactionService service; public RecurringTransactionController(RecurringTransactionService service){this.service=service;}
 private UUID user(Jwt jwt){return UUID.fromString(jwt.getSubject());}
 @PostMapping public ResponseEntity<Response> create(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody Request r){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(user(jwt),r));}
 @GetMapping public List<Response> list(@AuthenticationPrincipal Jwt jwt){return service.list(user(jwt));}
 @GetMapping("/{id}") public Response get(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){return service.get(user(jwt),id);}
 @PutMapping("/{id}") public Response update(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id,@Valid @RequestBody Request r){return service.update(user(jwt),id,r);}
 @PatchMapping("/{id}/pause") public Response pause(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){return service.pause(user(jwt),id);}
 @PatchMapping("/{id}/resume") public Response resume(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){return service.resume(user(jwt),id);}
 @PostMapping("/{id}/skip") public Response skip(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){return service.skip(user(jwt),id);}
 @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){service.delete(user(jwt),id);return ResponseEntity.noContent().build();}
 @GetMapping("/{id}/occurrences") public OccurrencePage history(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size){return service.history(user(jwt),id,page,size);}
}
