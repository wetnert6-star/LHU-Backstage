package com.example.lhubackend.service;

import com.example.lhubackend.dto.request.CreateOrderRequest;
import com.example.lhubackend.dto.response.OrderResponse;
import com.example.lhubackend.entity.Order;
import com.example.lhubackend.entity.OrderItem;
import com.example.lhubackend.repository.OrderRepository;
import com.example.lhubackend.repository.OrderItemRepository;
import com.example.lhubackend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final UserRepository userRepository;

    /**
     * 建立新訂單
     */
    @Transactional
    public OrderResponse createOrder(Long userId, CreateOrderRequest request) {
        log.info("Creating order for user: {}", userId);

        // 驗證使用者存在
        userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("使用者不存在"));

        // 計算總金額
        BigDecimal totalAmount = calculateTotalAmount(request.getItems());

        // 建立訂單
        Order order = Order.builder()
                .userId(userId)
                .pickupMethod(request.getPickupMethod())
                .status(Order.OrderStatus.PROCESSING)
                .totalAmount(totalAmount)
                .orderDate(LocalDateTime.now())
                .build();

        Order savedOrder = orderRepository.save(order);

        // 建立訂單項目
        List<OrderItem> orderItems = new ArrayList<>();
        for (CreateOrderRequest.OrderItemRequest itemRequest : request.getItems()) {
            OrderItem orderItem = OrderItem.builder()
                    .orderId(savedOrder.getOrderId())
                    .bookTitle(itemRequest.getBookTitle())
                    .isbn(itemRequest.getIsbn())
                    .publisher(itemRequest.getPublisher())
                    .quantity(itemRequest.getQuantity() != null ? itemRequest.getQuantity() : 1)
                    .price(itemRequest.getPrice() != null ? itemRequest.getPrice() : BigDecimal.ZERO)
                    .build();

            orderItems.add(orderItem);
        }

        List<OrderItem> savedOrderItems = orderItemRepository.saveAll(orderItems);
        savedOrder.setOrderItems(savedOrderItems);

        log.info("Order created successfully with ID: {}", savedOrder.getOrderId());
        return OrderResponse.fromEntity(savedOrder);
    }

    /**
     * 根據使用者ID查詢訂單列表
     */
    public List<OrderResponse> getOrdersByUserId(Long userId) {
        log.info("Fetching orders for user: {}", userId);

        List<Order> orders = orderRepository.findByUserIdOrderByOrderDateDesc(userId);
        
        // 手動載入訂單項目和使用者資訊以避免 N+1 問題
        for (Order order : orders) {
            List<OrderItem> items = orderItemRepository.findByOrderIdOrderByOrderItemId(order.getOrderId());
            order.setOrderItems(items);
            
            // 載入使用者資訊
            if (order.getUserId() != null) {
                userRepository.findById(order.getUserId()).ifPresent(order::setUser);
            }
        }

        return orders.stream()
                .map(OrderResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * 根據使用者ID查詢訂單列表（分頁）
     */
    public Page<OrderResponse> getOrdersByUserId(Long userId, Pageable pageable) {
        log.info("Fetching orders for user: {} with pagination", userId);

        Page<Order> orderPage = orderRepository.findByUserIdOrderByOrderDateDesc(userId, pageable);
        
        // 手動載入訂單項目和使用者資訊
        for (Order order : orderPage.getContent()) {
            List<OrderItem> items = orderItemRepository.findByOrderIdOrderByOrderItemId(order.getOrderId());
            order.setOrderItems(items);
            
            // 載入使用者資訊
            if (order.getUserId() != null) {
                userRepository.findById(order.getUserId()).ifPresent(order::setUser);
            }
        }

        return orderPage.map(OrderResponse::fromEntity);
    }

    /**
     * 根據訂單ID和使用者ID查詢單一訂單
     */
    public OrderResponse getOrderById(Long orderId, Long userId) {
        log.info("Fetching order: {} for user: {}", orderId, userId);

        Order order = orderRepository.findByOrderIdAndUserId(orderId, userId)
                .orElseThrow(() -> new RuntimeException("訂單不存在或無權限查看"));

        List<OrderItem> items = orderItemRepository.findByOrderIdOrderByOrderItemId(orderId);
        order.setOrderItems(items);
        
        // 載入使用者資訊
        if (order.getUserId() != null) {
            userRepository.findById(order.getUserId()).ifPresent(order::setUser);
        }

        return OrderResponse.fromEntity(order);
    }

    /**
     * 管理員專用：根據訂單ID查詢單一訂單（不檢查使用者權限）
     */
    public OrderResponse getOrderByIdForAdmin(Long orderId) {
        log.info("Admin fetching order: {}", orderId);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("訂單不存在"));

        List<OrderItem> items = orderItemRepository.findByOrderIdOrderByOrderItemId(orderId);
        order.setOrderItems(items);
        
        // 載入使用者資訊
        if (order.getUserId() != null) {
            userRepository.findById(order.getUserId()).ifPresent(order::setUser);
        }

        return OrderResponse.fromEntity(order);
    }

    /**
     * 根據狀態查詢使用者訂單
     */
    public List<OrderResponse> getOrdersByStatus(Long userId, Order.OrderStatus status) {
        log.info("Fetching orders for user: {} with status: {}", userId, status);

        List<Order> orders = orderRepository.findByUserIdAndStatusOrderByOrderDateDesc(userId, status);
        
        for (Order order : orders) {
            List<OrderItem> items = orderItemRepository.findByOrderIdOrderByOrderItemId(order.getOrderId());
            order.setOrderItems(items);
            
            // 載入使用者資訊
            if (order.getUserId() != null) {
                userRepository.findById(order.getUserId()).ifPresent(order::setUser);
            }
        }

        return orders.stream()
                .map(OrderResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * 根據狀態查詢使用者訂單（分頁）
     */
    public Page<OrderResponse> getOrdersByStatus(Long userId, Order.OrderStatus status, Pageable pageable) {
        log.info("Fetching orders for user: {} with status: {} (pageable)", userId, status);

        Page<Order> orderPage = orderRepository.findByUserIdAndStatusOrderByOrderDateDesc(userId, status, pageable);
        
        return orderPage.map(order -> {
            List<OrderItem> items = orderItemRepository.findByOrderIdOrderByOrderItemId(order.getOrderId());
            order.setOrderItems(items);
            
            // 載入使用者資訊
            if (order.getUserId() != null) {
                userRepository.findById(order.getUserId()).ifPresent(order::setUser);
            }
            
            return OrderResponse.fromEntity(order);
        });
    }

    /**
     * 更新訂單狀態
     */
    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, Long userId, Order.OrderStatus status) {
        log.info("Updating order: {} status to: {} for user: {}", orderId, status, userId);

        Order order = orderRepository.findByOrderIdAndUserId(orderId, userId)
                .orElseThrow(() -> new RuntimeException("訂單不存在或無權限修改"));

        order.setStatus(status);
        Order updatedOrder = orderRepository.save(order);

        List<OrderItem> items = orderItemRepository.findByOrderIdOrderByOrderItemId(orderId);
        updatedOrder.setOrderItems(items);

        return OrderResponse.fromEntity(updatedOrder);
    }

    /**
     * 計算訂單總金額
     */
    private BigDecimal calculateTotalAmount(List<CreateOrderRequest.OrderItemRequest> items) {
        return items.stream()
                .map(item -> {
                    BigDecimal price = item.getPrice() != null ? item.getPrice() : BigDecimal.ZERO;
                    Integer quantity = item.getQuantity() != null ? item.getQuantity() : 1;
                    return price.multiply(BigDecimal.valueOf(quantity));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 查詢使用者訂單統計
     */
    public OrderStatistics getOrderStatistics(Long userId) {
        Long totalOrders = orderRepository.countByUserId(userId);
        Long processingOrders = orderRepository.countByUserIdAndStatus(userId, Order.OrderStatus.PROCESSING);
        Long completedOrders = orderRepository.countByUserIdAndStatus(userId, Order.OrderStatus.COMPLETED);
        Long cancelledOrders = orderRepository.countByUserIdAndStatus(userId, Order.OrderStatus.CANCELLED);

        return new OrderStatistics(totalOrders, processingOrders, completedOrders, cancelledOrders);
    }

    /**
     * 管理員專用：獲取所有訂單
     */
    public List<OrderResponse> getAllOrders() {
        log.info("Admin fetching all orders");

        List<Order> orders = orderRepository.findAllByOrderByOrderDateDesc();
        
        // 手動載入訂單項目和使用者資訊以避免 N+1 問題
        for (Order order : orders) {
            List<OrderItem> items = orderItemRepository.findByOrderIdOrderByOrderItemId(order.getOrderId());
            order.setOrderItems(items);
            
            // 載入使用者資訊
            if (order.getUserId() != null) {
                userRepository.findById(order.getUserId()).ifPresent(order::setUser);
            }
        }

        return orders.stream()
                .map(OrderResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * 管理員專用：獲取所有訂單（分頁）
     */
    public Page<OrderResponse> getAllOrders(Pageable pageable) {
        log.info("Admin fetching all orders with pagination: page {}, size {}", 
                pageable.getPageNumber(), pageable.getPageSize());

        Page<Order> orderPage = orderRepository.findAllByOrderByOrderDateDesc(pageable);
        
        // 手動載入訂單項目和使用者資訊
        for (Order order : orderPage.getContent()) {
            List<OrderItem> items = orderItemRepository.findByOrderIdOrderByOrderItemId(order.getOrderId());
            order.setOrderItems(items);
            
            // 載入使用者資訊
            if (order.getUserId() != null) {
                userRepository.findById(order.getUserId()).ifPresent(order::setUser);
            }
        }

        return orderPage.map(OrderResponse::fromEntity);
    }

    /**
     * 管理員專用：根據狀態獲取所有訂單
     */
    public List<OrderResponse> getAllOrdersByStatus(Order.OrderStatus status) {
        log.info("Admin fetching all orders with status: {}", status);

        List<Order> orders = orderRepository.findByStatusOrderByOrderDateDesc(status);
        
        // 手動載入訂單項目和使用者資訊
        for (Order order : orders) {
            List<OrderItem> items = orderItemRepository.findByOrderIdOrderByOrderItemId(order.getOrderId());
            order.setOrderItems(items);
            
            // 載入使用者資訊
            if (order.getUserId() != null) {
                userRepository.findById(order.getUserId()).ifPresent(order::setUser);
            }
        }

        return orders.stream()
                .map(OrderResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * 管理員專用：根據狀態獲取所有訂單（分頁）
     */
    public Page<OrderResponse> getAllOrdersByStatus(Order.OrderStatus status, Pageable pageable) {
        log.info("Admin fetching all orders with status {} and pagination: page {}, size {}", 
                status, pageable.getPageNumber(), pageable.getPageSize());

        Page<Order> orderPage = orderRepository.findByStatusOrderByOrderDateDesc(status, pageable);
        
        // 手動載入訂單項目和使用者資訊
        for (Order order : orderPage.getContent()) {
            List<OrderItem> items = orderItemRepository.findByOrderIdOrderByOrderItemId(order.getOrderId());
            order.setOrderItems(items);
            
            // 載入使用者資訊
            if (order.getUserId() != null) {
                userRepository.findById(order.getUserId()).ifPresent(order::setUser);
            }
        }

        return orderPage.map(OrderResponse::fromEntity);
    }

    /**
     * 管理員專用：更新任意訂單狀態
     */
    @Transactional
    public OrderResponse updateAnyOrderStatus(Long orderId, Order.OrderStatus status) {
        log.info("Admin updating order {} status to {}", orderId, status);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("訂單不存在"));

        order.setStatus(status);
        order.setUpdatedAt(LocalDateTime.now());
        Order updatedOrder = orderRepository.save(order);

        // 載入訂單項目
        List<OrderItem> items = orderItemRepository.findByOrderIdOrderByOrderItemId(orderId);
        updatedOrder.setOrderItems(items);

        log.info("Admin successfully updated order {} status to {}", orderId, status);
        return OrderResponse.fromEntity(updatedOrder);
    }

    public static class OrderStatistics {
        public final Long totalOrders;
        public final Long processingOrders;
        public final Long completedOrders;
        public final Long cancelledOrders;

        public OrderStatistics(Long totalOrders, Long processingOrders, Long completedOrders, Long cancelledOrders) {
            this.totalOrders = totalOrders;
            this.processingOrders = processingOrders;
            this.completedOrders = completedOrders;
            this.cancelledOrders = cancelledOrders;
        }
    }
}
