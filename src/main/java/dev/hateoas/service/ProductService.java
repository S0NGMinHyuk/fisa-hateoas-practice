package dev.hateoas.service;

import dev.hateoas.dto.ProductResigterationRequest;
import dev.hateoas.dto.ProductResponse;
import dev.hateoas.dto.ProductUpdateRequest;
import dev.hateoas.entity.Category;
import dev.hateoas.entity.Product;
import dev.hateoas.entity.User;
import dev.hateoas.repository.ProductRepository;
import dev.hateoas.repository.UserRepository;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    /**
     * 새로운 Product를 데이터베이스에 등록하는 함수
     * @param request 새로 등록할 Product 정보
     * @param userId 등록하는 유저 ID (판매자)
     * @return 저장된 Product 정보
     */
    public ProductResponse register(ProductResigterationRequest request, Long userId) {
        User seller = getUser(userId);

        Product product = Product.builder()
                .name(request.name())
                .description(request.description())
                .price(request.price())
                .stock(request.stock())
                .category(request.category())
                .seller(seller)
                .build();

        productRepository.save(product);

        return ProductResponse.from(product);
    }

    /**
     * 카테고리 기반으로 Product 정보들을 조회해 반환하는 메서드
     * @param category 검색할 카테고리 이름
     * @param page
     * @param size
     * @return ProductResponse 페이지
     */
    public Page<ProductResponse> searchProducts(String category, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        Page<Product> products;
        if (category == null) {
            products = productRepository.findAll(pageable);
        } else {
            Category categoryEnum = Category.valueOf(category.toUpperCase());
            products = productRepository.findAllByCategory(categoryEnum, pageable);
        }

        return products.map(p -> ProductResponse.from(p));
    }

    /**
     * ProductId에 해당하는 상품의 정보를 반환하는 함수.
     * 판매자 외에는 조회할 수 없음.
     * @param productId 상품 아이디
     * @param userId 조회를 요청한 유저 아이디
     * @return 상품 정보 (ProductResponse)
     */
    public ProductResponse getProductDetail(long productId, long userId) {
        Product product = getProduct(productId);

        checkProductOwner(product, userId);

        return ProductResponse.from(product);
    }

    public ProductResponse update(ProductUpdateRequest request, Long userId) {
        long productId = request.id();
        Product product = getProduct(productId);

        checkProductOwner(product, userId);

        Product newProduct = Product.builder()
                .id(productId)
                .name(request.name())
                .description(request.description())
                .price(request.price())
                .stock(request.stock())
                .category(request.category())
                .seller(getUser(userId))
                .build();

        productRepository.save(newProduct);
        return ProductResponse.from(newProduct);
    }

    public ProductResponse delete(Long productId, Long userid) {
        Product product = getProduct(productId);
        checkProductOwner(product, userid);
        productRepository.delete(product);
        return ProductResponse.from(product);
    }

    /**
     * 데이터베이스에서 User 객체를 찾아 반환하는 메서드
     * @param id
     * @return User
     */
    private User getUser(long id) {
        return userRepository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found with id: " + id)
        );
    }

    /**
     * 데이터베이스에서 Product 객체를 찾아 반환하는 메서드
     * @param id
     * @return Product
     */
    private Product getProduct(long id) {
        return productRepository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found with id: " + id)
        );
    }

    /**
     * 상품의 주인이 현재 유저인지 검사하는 메서드
     * @param product 상품 객체
     * @param userId 현재 유저 ID
     */
    private void checkProductOwner(Product product, long userId) {
        if (userId != product.getSeller().getId()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "해당 상품의 판매자가 아닙니다.");
        }
    }
}
