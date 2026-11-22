package com.fintrack.savings.api;

import com.fintrack.savings.api.SavingsDtos.*;
import com.fintrack.savings.application.SavingsGoalService;
import com.fintrack.savings.domain.SavingsContribution.Type;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/savings-goals")
public class SavingsGoalController {
    private final SavingsGoalService service;
    public SavingsGoalController(SavingsGoalService service) { this.service=service; }
    private UUID user(Jwt jwt) { return UUID.fromString(jwt.getSubject()); }
    @PostMapping public ResponseEntity<GoalResponse> create(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody GoalRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(user(jwt),r));}
    @GetMapping public List<GoalResponse> list(@AuthenticationPrincipal Jwt jwt){return service.list(user(jwt));}
    @GetMapping("/{id}") public GoalResponse get(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){return service.get(user(jwt),id);}
    @PutMapping("/{id}") public GoalResponse update(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id,@Valid @RequestBody GoalRequest r){return service.update(user(jwt),id,r);}
    @PatchMapping("/{id}/pause") public GoalResponse pause(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){return service.pause(user(jwt),id);}
    @PatchMapping("/{id}/resume") public GoalResponse resume(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){return service.resume(user(jwt),id);}
    @PatchMapping("/{id}/archive") public GoalResponse archive(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){return service.archive(user(jwt),id);}
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){service.delete(user(jwt),id);return ResponseEntity.noContent().build();}
    @PostMapping("/{id}/contributions") public GoalResponse add(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id,@Valid @RequestBody ContributionRequest r){return service.contribute(user(jwt),id,r,Type.ADD);}
    @PostMapping("/{id}/withdrawals") public GoalResponse withdraw(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id,@Valid @RequestBody ContributionRequest r){return service.contribute(user(jwt),id,r,Type.WITHDRAW);}
    @GetMapping("/{id}/contributions") public ContributionPage history(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size){return service.history(user(jwt),id,page,size);}
}
