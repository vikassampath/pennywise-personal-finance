package com.fintrack.category.api;

import com.fintrack.category.api.CategoryDtos.*;
import com.fintrack.category.application.CategoryService;
import com.fintrack.category.domain.Category;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {
    private final CategoryService service;
    public CategoryController(CategoryService service){this.service=service;}
    @GetMapping public List<CategoryResponse> list(@AuthenticationPrincipal Jwt jwt,@RequestParam(required=false) Category.Type type){
        return service.list(UUID.fromString(jwt.getSubject()),type);
    }
    @PostMapping public ResponseEntity<CategoryResponse> create(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody CreateCategoryRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(UUID.fromString(jwt.getSubject()),request));
    }
    @GetMapping("/{id}") public CategoryResponse get(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){
        return service.get(UUID.fromString(jwt.getSubject()),id);
    }
    @PutMapping("/{id}") public CategoryResponse update(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id,@Valid @RequestBody UpdateCategoryRequest request){
        return service.update(UUID.fromString(jwt.getSubject()),id,request);
    }
    @DeleteMapping("/{id}") public ResponseEntity<Void> deactivate(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){
        service.deactivate(UUID.fromString(jwt.getSubject()),id);return ResponseEntity.noContent().build();
    }
}
