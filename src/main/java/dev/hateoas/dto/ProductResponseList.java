package dev.hateoas.dto;

import dev.hateoas.entity.Category;
import dev.hateoas.entity.Product;
import java.util.List;
import lombok.Builder;
import lombok.Getter;
import org.springframework.hateoas.RepresentationModel;

@Builder
@Getter
public class ProductResponseList extends RepresentationModel<ProductResponseList> {
    private List<ProductResponse> products;
}
