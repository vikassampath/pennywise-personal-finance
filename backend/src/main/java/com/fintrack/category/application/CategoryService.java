package com.fintrack.category.application;

import com.fintrack.category.api.CategoryDtos.*;
import com.fintrack.category.domain.Category;
import com.fintrack.category.infrastructure.CategoryRepository;
import com.fintrack.transaction.infrastructure.TransactionRepository;
import com.fintrack.user.domain.AppUser;
import com.fintrack.user.infrastructure.AppUserRepository;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CategoryService {
    private final CategoryRepository categories;
    private final AppUserRepository users;
    private final TransactionRepository transactions;
    public CategoryService(CategoryRepository categories, AppUserRepository users, TransactionRepository transactions) {
        this.categories=categories; this.users=users; this.transactions=transactions;
    }
    public List<CategoryResponse> list(UUID userId, Category.Type type) {
        var result=type == null ? categories.findByUserId(userId) : categories.findByUserIdAndTypeAndActiveTrue(userId,type);
        return result.stream().map(this::toResponse).toList();
    }
    public CategoryResponse get(UUID userId, UUID categoryId){
        return toResponse(categories.findByIdAndUserId(categoryId,userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Category not found")));
    }
    @Transactional
    public CategoryResponse create(UUID userId, CreateCategoryRequest request){
        AppUser user=users.findById(userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid session"));
        String name=request.name().trim();
        if(categories.existsByUserIdAndTypeAndNameIgnoreCase(userId,request.type(),name))
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Category already exists");
        return toResponse(categories.save(new Category(user,name,request.type(),request.color(),request.icon())));
    }
    @Transactional
    public CategoryResponse update(UUID userId, UUID categoryId, UpdateCategoryRequest request){
        Category category=categories.findByIdAndUserId(categoryId,userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Category not found"));
        String name=request.name().trim();
        if(!category.getName().equalsIgnoreCase(name) && categories.existsByUserIdAndTypeAndNameIgnoreCase(userId,category.getType(),name))
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Category already exists");
        category.update(name,request.color() == null ? category.getColor() : request.color(),request.icon() == null ? category.getIcon() : request.icon());
        return toResponse(category);
    }
    @Transactional
    public void deactivate(UUID userId, UUID categoryId){
        Category category=categories.findByIdAndUserId(categoryId,userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Category not found"));
        if(transactions.existsByUserIdAndCategoryId(userId,categoryId))
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Category is referenced by transactions");
        category.deactivate();
    }
    @Transactional
    public void seedDefaults(AppUser user){
        Map<Category.Type,List<String>> defaults=Map.of(
            Category.Type.EXPENSE,List.of("Food & Dining","Transportation","Shopping","Bills & Utilities","Healthcare","Education","Entertainment","Housing","Travel","Other"),
            Category.Type.INCOME,List.of("Salary","Freelance","Business","Investments","Other"));
        defaults.forEach((type,names)->names.forEach(name->{
            if(!categories.existsByUserIdAndTypeAndNameIgnoreCase(user.getId(),type,name))
                categories.save(new Category(user,name,type,type==Category.Type.INCOME?"#059669":"#64748B","circle"));
        }));
    }
    public CategoryResponse toResponse(Category category){
        return new CategoryResponse(category.getId(),category.getName(),category.getType(),category.isActive(),category.getColor(),category.getIcon());
    }
}
