package dev.hateoas.controller;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import dev.hateoas.dto.ProductResigterationRequest;
import dev.hateoas.dto.ProductResponse;
import dev.hateoas.dto.ProductResponseList;
import dev.hateoas.dto.ProductUpdateRequest;
import dev.hateoas.entity.Product;
import dev.hateoas.filter.CustomUserDetails;
import dev.hateoas.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.data.domain.Page;
import org.springframework.hateoas.Link;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RequiredArgsConstructor
@Tag(name = "Product", description = "상품 관련 API")
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    @Value("${app.swagger-url}")
    private String swaggerUrl;

    /**
     * 상품 등록 API
     * @param request
     * @param userDetails
     * @return 등록된 상품 정보
     */
    @Operation(summary = "상품 등록", description = "새로운 상품을 시스템에 등록합니다.")
    @PostMapping("")
    public ResponseEntity<ProductResponse> registerProduct(
            @RequestBody @Valid ProductResigterationRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        ProductResponse response = productService.register(request, userDetails.getId());

        // 1. self 링크
        response.add(linkTo(methodOn(ProductController.class)
                .getProductDetail(response.getId(), userDetails)).withSelfRel());

        // 2. profile 링크 (설정 파일의 swaggerUrl 활용)
        response.add(Link.of(swaggerUrl).withRel("profile"));

        // 3. list 링크 (템플릿 처리 포함)
        String listHref = linkTo(methodOn(ProductController.class)
                .getAllProducts(null, 0, 10)).withSelfRel().getHref() + "{&category}";
        response.add(Link.of(listHref).withRel("list-products").withType("GET"));

        // 4. update 링크
        response.add(linkTo(methodOn(ProductController.class)
                .updateProduct(null, userDetails)).withRel("update-product").withType("PUT"));

        // 5. delete 링크
        response.add(linkTo(methodOn(ProductController.class)
                .deleteProduct(response.getId(), userDetails)).withRel("delete-product").withType("DELETE"));

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * 카테고리에 맞는 모든 상품 조회 API
     * @param category
     * @param page
     * @param size
     * @return 카테고리와 페이지네이션에 맞는 상품 정보들
     */
    @Operation(summary = "상품 조회", description = "카테고리별로 상품 목록을 페이징하여 조회합니다.")
    @GetMapping("")
    public ResponseEntity<ProductResponseList> getAllProducts(
            @RequestParam String category,
            @RequestParam @DefaultValue("0") int page,
            @RequestParam @DefaultValue("5") int size
    ) {
        Page<ProductResponse> productPage = productService.searchProducts(category, page, size);

        ProductResponseList response = ProductResponseList.builder()
                .products(productPage.getContent())
                .build();

        // 1. self 링크
        response.add(linkTo(methodOn(ProductController.class)
                .getAllProducts(category, page, size)).withSelfRel());

        // 2. profile 링크 (설정 파일의 swaggerUrl 활용)
        response.add(Link.of(swaggerUrl).withRel("profile"));

        // 4. next 링크 (다음 페이지가 있을 때만 추가)
        if (productPage.hasNext()) {
            response.add(linkTo(methodOn(ProductController.class)
                    .getAllProducts(category, page + 1, size)).withRel("next"));
        }

        // 5. previous 링크 (이전 페이지가 있을 때 추가 - 선택사항)
        if (productPage.hasPrevious()) {
            response.add(linkTo(methodOn(ProductController.class)
                    .getAllProducts(category, page - 1, size)).withRel("prev"));
        }

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(summary = "상품 수정", description = "상품 정보를 시스템에 수정합니다.")
    @PutMapping("")
    public ResponseEntity<ProductResponse> updateProduct(
            @RequestBody @Valid ProductUpdateRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        ProductResponse response = productService.update(request, userDetails.getId());
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /**
     * 특정 상품의 정보를 조회하는 API
     * @param productId 조회할 상품의 ID
     * @param userDetails
     * @return
     */
    @Operation(summary = "특정 상품 조회", description = "특정 상품의 세부정보를 조회합니다.")
    @GetMapping("/{productId}")
    public ResponseEntity<ProductResponse> getProductDetail(
            @PathVariable Long productId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        ProductResponse response = productService.getProductDetail(productId, userDetails.getId());
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(summary = "상품 삭제", description = "상품 정보를 시스템에서 삭제합니다.")
    @DeleteMapping("/{productId}")
    public ResponseEntity<ProductResponse> deleteProduct(
            @PathVariable Long productId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        ProductResponse response = productService.delete(productId, userDetails.getId());
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(response);
    }
}
