package com.fintrack.category.application;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import com.fintrack.category.api.CategoryDtos.*;
import com.fintrack.category.domain.Category;
import com.fintrack.category.infrastructure.CategoryRepository;
import com.fintrack.transaction.infrastructure.TransactionRepository;
import com.fintrack.user.domain.AppUser;
import com.fintrack.user.infrastructure.AppUserRepository;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTests {
    @Mock CategoryRepository categories;
    @Mock AppUserRepository users;
    @Mock TransactionRepository transactions;

    @Test
    void rejectsDuplicateCategoryName() {
        UUID userId=UUID.randomUUID();
        AppUser user=new AppUser("test@example.com","hash","Test");
        when(users.findById(userId)).thenReturn(Optional.of(user));
        when(categories.existsByUserIdAndTypeAndNameIgnoreCase(userId,Category.Type.EXPENSE,"Food"))
            .thenReturn(true);
        CategoryService service=new CategoryService(categories,users,transactions);
        CreateCategoryRequest request=new CreateCategoryRequest("Food",Category.Type.EXPENSE,"#123456","circle");
        assertThatThrownBy(() -> service.create(userId,request))
            .isInstanceOf(ResponseStatusException.class)
            .hasMessageContaining("409");
    }
}
