package com.fintrack.category.api;

import com.fintrack.category.domain.Category.Type;
import jakarta.validation.constraints.*;
import java.util.UUID;

public final class CategoryDtos {
    private CategoryDtos() {}
    public record CreateCategoryRequest(@NotBlank @Size(max=100) String name,
        @NotNull Type type, @Pattern(regexp="#[0-9A-Fa-f]{6}") String color,
        @Size(max=50) String icon) {}
    public record UpdateCategoryRequest(@NotBlank @Size(max=100) String name,
        @Pattern(regexp="#[0-9A-Fa-f]{6}") String color, @Size(max=50) String icon) {}
    public record CategoryResponse(UUID id, String name, Type type, boolean active, String color, String icon) {}
}
