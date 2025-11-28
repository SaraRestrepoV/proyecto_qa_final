package com.sivalabs.bookstore.inventory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("InventoryService Unit Tests")
class InventoryServiceTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @InjectMocks
    private InventoryService inventoryService;

    private InventoryEntity testInventory;

    @BeforeEach
    void setUp() {
        testInventory = new InventoryEntity();
        testInventory.setId(1L);
        testInventory.setProductCode("P001");
        testInventory.setQuantity(100L);
    }

    @Test
    @DisplayName("Should decrease stock level when product exists")
    void shouldDecreaseStockLevelWhenProductExists() {
        // Arrange
        String productCode = "P001";
        int quantityToDecrease = 5;
        long initialStock = 100L;
        long expectedStock = 95L;

        when(inventoryRepository.findByProductCode(productCode)).thenReturn(Optional.of(testInventory));

        ArgumentCaptor<InventoryEntity> inventoryCaptor = ArgumentCaptor.forClass(InventoryEntity.class);

        // Act
        inventoryService.decreaseStockLevel(productCode, quantityToDecrease);

        // Assert
        verify(inventoryRepository).findByProductCode(productCode);
        verify(inventoryRepository).save(inventoryCaptor.capture());

        InventoryEntity savedInventory = inventoryCaptor.getValue();
        assertThat(savedInventory.getQuantity()).isEqualTo(expectedStock);
        assertThat(savedInventory.getProductCode()).isEqualTo(productCode);
    }

    @Test
    @DisplayName("Should handle gracefully when product code does not exist")
    void shouldHandleGracefullyWhenProductCodeDoesNotExist() {
        // Arrange
        String invalidProductCode = "INVALID999";
        int quantityToDecrease = 5;

        when(inventoryRepository.findByProductCode(invalidProductCode)).thenReturn(Optional.empty());

        // Act
        inventoryService.decreaseStockLevel(invalidProductCode, quantityToDecrease);

        // Assert
        verify(inventoryRepository).findByProductCode(invalidProductCode);
        verify(inventoryRepository, never()).save(any(InventoryEntity.class));
    }

    @Test
    @DisplayName("Should return stock level when product exists")
    void shouldReturnStockLevelWhenProductExists() {
        // Arrange
        String productCode = "P001";
        long expectedStock = 100L;

        when(inventoryRepository.findByProductCode(productCode)).thenReturn(Optional.of(testInventory));

        // Act
        Long result = inventoryService.getStockLevel(productCode);

        // Assert
        assertThat(result).isEqualTo(expectedStock);
        verify(inventoryRepository).findByProductCode(productCode);
    }

    @Test
    @DisplayName("Should return zero when product does not exist")
    void shouldReturnZeroWhenProductDoesNotExist() {
        // Arrange
        String invalidProductCode = "INVALID999";

        when(inventoryRepository.findByProductCode(invalidProductCode)).thenReturn(Optional.empty());

        // Act
        Long result = inventoryService.getStockLevel(invalidProductCode);

        // Assert
        assertThat(result).isEqualTo(0L);
        verify(inventoryRepository).findByProductCode(invalidProductCode);
    }

    @Test
    @DisplayName("Should handle large quantity decrease correctly")
    void shouldHandleLargeQuantityDecreaseCorrectly() {
        // Arrange
        String productCode = "P001";
        int largeQuantity = 150; // More than available stock
        long initialStock = 100L;
        long expectedStock = -50L; // Business logic allows negative stock

        when(inventoryRepository.findByProductCode(productCode)).thenReturn(Optional.of(testInventory));

        ArgumentCaptor<InventoryEntity> inventoryCaptor = ArgumentCaptor.forClass(InventoryEntity.class);

        // Act
        inventoryService.decreaseStockLevel(productCode, largeQuantity);

        // Assert
        verify(inventoryRepository).save(inventoryCaptor.capture());

        InventoryEntity savedInventory = inventoryCaptor.getValue();
        assertThat(savedInventory.getQuantity()).isEqualTo(expectedStock);
    }
}
