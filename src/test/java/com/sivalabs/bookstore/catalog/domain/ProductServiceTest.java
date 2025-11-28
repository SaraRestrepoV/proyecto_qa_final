package com.sivalabs.bookstore.catalog.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sivalabs.bookstore.common.models.PagedResult;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductService Unit Tests")
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private ProductEntity testProduct;

    @BeforeEach
    void setUp() {
        testProduct = new ProductEntity();
        testProduct.setId(1L);
        testProduct.setCode("P001");
        testProduct.setName("Clean Code");
        testProduct.setDescription("A Handbook of Agile Software Craftsmanship");
        testProduct.setPrice(new BigDecimal("45.99"));
        testProduct.setImageUrl("https://example.com/clean-code.jpg");
    }

    @Test
    @DisplayName("Should return paged products when page number is valid")
    void shouldReturnPagedProductsWhenPageNumberIsValid() {
        // Arrange
        List<ProductEntity> products = createProductList(15);
        Page<ProductEntity> productPage = new PageImpl<>(products.subList(0, 10), Pageable.ofSize(10), 15);

        when(productRepository.findAll(any(Pageable.class))).thenReturn(productPage);

        // Act
        PagedResult<ProductEntity> result = productService.getProducts(1);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.data()).hasSize(10);
        assertThat(result.totalElements()).isEqualTo(15);
        assertThat(result.pageNumber()).isEqualTo(1);
        assertThat(result.totalPages()).isEqualTo(2);
        assertThat(result.isFirst()).isTrue();
        assertThat(result.hasNext()).isTrue();

        verify(productRepository).findAll(any(Pageable.class));
    }

    @Test
    @DisplayName("Should return first page when page number is zero or negative")
    void shouldReturnFirstPageWhenPageNumberIsZeroOrNegative() {
        // Arrange
        List<ProductEntity> products = createProductList(10);
        Page<ProductEntity> productPage = new PageImpl<>(products, Pageable.ofSize(10), 10);

        when(productRepository.findAll(any(Pageable.class))).thenReturn(productPage);

        // Act - Test with page 0
        PagedResult<ProductEntity> resultZero = productService.getProducts(0);

        // Act - Test with negative page
        PagedResult<ProductEntity> resultNegative = productService.getProducts(-1);

        // Assert
        assertThat(resultZero.pageNumber()).isEqualTo(1);
        assertThat(resultNegative.pageNumber()).isEqualTo(1);
        assertThat(resultZero.data()).hasSize(10);
        assertThat(resultNegative.data()).hasSize(10);
    }

    @Test
    @DisplayName("Should return product when code exists")
    void shouldReturnProductWhenCodeExists() {
        // Arrange
        String productCode = "P001";
        when(productRepository.findByCode(productCode)).thenReturn(Optional.of(testProduct));

        // Act
        Optional<ProductEntity> result = productService.getByCode(productCode);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getCode()).isEqualTo(productCode);
        assertThat(result.get().getName()).isEqualTo("Clean Code");
        assertThat(result.get().getPrice()).isEqualTo(new BigDecimal("45.99"));

        verify(productRepository).findByCode(productCode);
    }

    @Test
    @DisplayName("Should return empty when code does not exist")
    void shouldReturnEmptyWhenCodeDoesNotExist() {
        // Arrange
        String invalidCode = "INVALID999";
        when(productRepository.findByCode(invalidCode)).thenReturn(Optional.empty());

        // Act
        Optional<ProductEntity> result = productService.getByCode(invalidCode);

        // Assert
        assertThat(result).isEmpty();

        verify(productRepository).findByCode(invalidCode);
    }

    // Helper method to create test data
    private List<ProductEntity> createProductList(int count) {
        List<ProductEntity> products = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            ProductEntity product = new ProductEntity();
            product.setId((long) i);
            product.setCode("P" + String.format("%03d", i));
            product.setName("Product " + i);
            product.setDescription("Description for product " + i);
            product.setPrice(new BigDecimal("10.00").add(new BigDecimal(i)));
            products.add(product);
        }
        return products;
    }
}
