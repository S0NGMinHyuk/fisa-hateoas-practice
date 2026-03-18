package dev.hateoas.dto;

import dev.hateoas.entity.Category;
import dev.hateoas.entity.Product;
import lombok.Builder;
import lombok.Getter;
import org.springframework.hateoas.RepresentationModel;

@Builder
@Getter
public class ProductResponse extends RepresentationModel<ProductResponse> {
    private Long id;
    private String name;
    private String description;
    private Long price;
    private Long stock;
    private Category category;
    private Long userId;

    public static ProductResponse from(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stock(product.getStock())
                .category(product.getCategory())
                .userId(product.getSeller().getId())
                .build();
    }
}
