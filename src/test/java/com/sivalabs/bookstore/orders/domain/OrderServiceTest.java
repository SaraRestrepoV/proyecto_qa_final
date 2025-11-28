package com.sivalabs.bookstore.orders.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sivalabs.bookstore.orders.domain.models.Customer;
import com.sivalabs.bookstore.orders.domain.models.OrderCreatedEvent;
import com.sivalabs.bookstore.orders.domain.models.OrderItem;
import com.sivalabs.bookstore.orders.domain.models.OrderStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrderService Unit Tests")
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private OrderService orderService;

    private OrderEntity testOrder;
    private Customer testCustomer;
    private OrderItem testOrderItem;

    @BeforeEach
    void setUp() {
        testCustomer = new Customer("Juan Pérez", "juan.perez@email.com", "3001234567");

        testOrderItem = new OrderItem("P001", "Clean Code", new BigDecimal("45.99"), 2);

        testOrder = new OrderEntity();
        testOrder.setId(1L);
        testOrder.setOrderNumber("ORD-2025-001");
        testOrder.setUserId(100L);
        testOrder.setCustomer(testCustomer);
        testOrder.setDeliveryAddress("Calle 123 #45-67, Bogotá");
        testOrder.setOrderItem(testOrderItem);
        testOrder.setStatus(OrderStatus.NEW);
        testOrder.setCreatedAt(LocalDateTime.now());
    }

    @Test
    @DisplayName("Should create order successfully")
    void shouldCreateOrderSuccessfully() {
        // Arrange
        when(orderRepository.save(any(OrderEntity.class))).thenReturn(testOrder);

        // Act
        OrderEntity result = orderService.createOrder(testOrder);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getOrderNumber()).isEqualTo("ORD-2025-001");
        assertThat(result.getStatus()).isEqualTo(OrderStatus.NEW);
        assertThat(result.getCustomer().name()).isEqualTo("Juan Pérez");
        assertThat(result.getOrderItem().code()).isEqualTo("P001");
        assertThat(result.getOrderItem().quantity()).isEqualTo(2);

        verify(orderRepository).save(any(OrderEntity.class));
    }

    @Test
    @DisplayName("Should publish OrderCreatedEvent when order is created")
    void shouldPublishOrderCreatedEventWhenOrderIsCreated() {
        // Arrange
        when(orderRepository.save(any(OrderEntity.class))).thenReturn(testOrder);
        ArgumentCaptor<OrderCreatedEvent> eventCaptor = ArgumentCaptor.forClass(OrderCreatedEvent.class);

        // Act
        orderService.createOrder(testOrder);

        // Assert
        verify(eventPublisher, times(1)).publishEvent(eventCaptor.capture());

        OrderCreatedEvent capturedEvent = eventCaptor.getValue();
        assertThat(capturedEvent.orderNumber()).isEqualTo("ORD-2025-001");
        assertThat(capturedEvent.productCode()).isEqualTo("P001");
        assertThat(capturedEvent.quantity()).isEqualTo(2);
        assertThat(capturedEvent.customer()).isEqualTo(testCustomer);
    }

    @Test
    @DisplayName("Should find order by order number and user id")
    void shouldFindOrderByOrderNumberAndUserId() {
        // Arrange
        String orderNumber = "ORD-2025-001";
        Long userId = 100L;
        when(orderRepository.findByOrderNumberAndUserId(orderNumber, userId)).thenReturn(Optional.of(testOrder));

        // Act
        Optional<OrderEntity> result = orderService.findOrder(orderNumber, userId);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getOrderNumber()).isEqualTo(orderNumber);
        assertThat(result.get().getUserId()).isEqualTo(userId);

        verify(orderRepository).findByOrderNumberAndUserId(orderNumber, userId);
    }

    @Test
    @DisplayName("Should return empty when order not found")
    void shouldReturnEmptyWhenOrderNotFound() {
        // Arrange
        String orderNumber = "ORD-INVALID";
        Long userId = 999L;
        when(orderRepository.findByOrderNumberAndUserId(orderNumber, userId)).thenReturn(Optional.empty());

        // Act
        Optional<OrderEntity> result = orderService.findOrder(orderNumber, userId);

        // Assert
        assertThat(result).isEmpty();

        verify(orderRepository).findByOrderNumberAndUserId(orderNumber, userId);
    }

    @Test
    @DisplayName("Should find all orders by user id ordered by id descending")
    void shouldFindAllOrdersByUserIdOrderedByIdDescending() {
        // Arrange
        Long userId = 100L;

        OrderEntity order1 = createOrder(1L, "ORD-2025-001");
        OrderEntity order2 = createOrder(2L, "ORD-2025-002");
        OrderEntity order3 = createOrder(3L, "ORD-2025-003");

        List<OrderEntity> orders = Arrays.asList(order3, order2, order1); // Descending order

        when(orderRepository.findAllByUserId(eq(userId), any(Sort.class))).thenReturn(orders);

        // Act
        List<OrderEntity> result = orderService.findOrders(userId);

        // Assert
        assertThat(result).hasSize(3);
        assertThat(result.get(0).getId()).isEqualTo(3L);
        assertThat(result.get(1).getId()).isEqualTo(2L);
        assertThat(result.get(2).getId()).isEqualTo(1L);

        ArgumentCaptor<Sort> sortCaptor = ArgumentCaptor.forClass(Sort.class);
        verify(orderRepository).findAllByUserId(eq(userId), sortCaptor.capture());

        Sort capturedSort = sortCaptor.getValue();
        assertThat(capturedSort.getOrderFor("id")).isNotNull();
        assertThat(capturedSort.getOrderFor("id").isDescending()).isTrue();
    }

    // Helper method to create test orders
    private OrderEntity createOrder(Long id, String orderNumber) {
        OrderEntity order = new OrderEntity();
        order.setId(id);
        order.setOrderNumber(orderNumber);
        order.setUserId(100L);
        order.setCustomer(testCustomer);
        order.setDeliveryAddress("Calle 123 #45-67, Bogotá");
        order.setOrderItem(testOrderItem);
        order.setStatus(OrderStatus.NEW);
        order.setCreatedAt(LocalDateTime.now());
        return order;
    }
}
