package com.fintrack.notification.api;

import com.fintrack.notification.api.BudgetAlertDtos.*;
import com.fintrack.notification.domain.BudgetAlert;
import com.fintrack.notification.infrastructure.BudgetAlertRepository;
import java.util.UUID;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;

@RestController
@RequestMapping("/api/v1/budget-alerts")
public class BudgetAlertController {
    private final BudgetAlertRepository alerts;
    public BudgetAlertController(BudgetAlertRepository alerts){this.alerts=alerts;}
    @GetMapping public Page<BudgetAlertResponse> list(@AuthenticationPrincipal Jwt jwt,
        @RequestParam(defaultValue="false") boolean unreadOnly,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size){
        PageRequest request=PageRequest.of(Math.max(page,0),Math.min(Math.max(size,1),100),Sort.by("createdAt").descending());
        Page<BudgetAlert> result=unreadOnly?alerts.findByUserIdAndReadFalse(UUID.fromString(jwt.getSubject()),request):
            alerts.findByUserId(UUID.fromString(jwt.getSubject()),request);
        return result.map(a->new BudgetAlertResponse(a.getId(),a.getBudgetId(),a.getType().name(),a.getMessage(),a.isRead(),a.getCreatedAt().toString()));
    }
    @PatchMapping("/{id}/read")
    @Transactional
    public ResponseEntity<BudgetAlertResponse> markRead(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){
        BudgetAlert alert=alerts.findByIdAndUserId(id,UUID.fromString(jwt.getSubject())).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Alert not found"));
        alert.markRead();
        return ResponseEntity.ok(new BudgetAlertResponse(alert.getId(),alert.getBudgetId(),alert.getType().name(),alert.getMessage(),alert.isRead(),alert.getCreatedAt().toString()));
    }
}
