package dev.hateoas.dto;

import dev.hateoas.entity.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record ProductUpdateRequest(
        @NotNull(message = "상품 아이디는 필수입니다.")
        Long id,

        @NotBlank(message = "이름은 필수입니다.")
        String name,

        @NotBlank(message = "설명은 필수입니다.")
        String description,

        @NotNull(message = "가격은 필수입니다.")
        @PositiveOrZero(message = "가격은 0원 이상이어야 합니다.")
        Long price,

        @NotNull(message = "재고는 필수입니다.")
        @PositiveOrZero(message = "재고는 0개 이상이어야 합니다.")
        Long stock,

        @NotNull(message = "카테고리는 필수입니다.")
        Category category
) {}
