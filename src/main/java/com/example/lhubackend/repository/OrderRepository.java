package com.example.lhubackend.repository;

import com.example.lhubackend.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * 根據使用者ID查詢訂單列表（分頁）
     */
    Page<Order> findByUserIdOrderByOrderDateDesc(Long userId, Pageable pageable);

    /**
     * 根據使用者ID查詢訂單列表
     */
    List<Order> findByUserIdOrderByOrderDateDesc(Long userId);

    /**
     * 根據使用者ID和訂單狀態查詢訂單
     */
    List<Order> findByUserIdAndStatusOrderByOrderDateDesc(Long userId, Order.OrderStatus status);

    /**
     * 根據使用者ID和訂單狀態查詢訂單（分頁）
     */
    Page<Order> findByUserIdAndStatusOrderByOrderDateDesc(Long userId, Order.OrderStatus status, Pageable pageable);

    /**
     * 根據訂單ID和使用者ID查詢單一訂單（確保使用者只能查看自己的訂單）
     */
    Optional<Order> findByOrderIdAndUserId(Long orderId, Long userId);

    /**
     * 查詢指定日期範圍內的訂單
     */
    @Query("SELECT o FROM Order o WHERE o.userId = :userId AND o.orderDate BETWEEN :startDate AND :endDate ORDER BY o.orderDate DESC")
    List<Order> findByUserIdAndOrderDateBetween(@Param("userId") Long userId, 
                                               @Param("startDate") LocalDateTime startDate, 
                                               @Param("endDate") LocalDateTime endDate);

    /**
     * 查詢使用者的訂單統計
     */
    @Query("SELECT COUNT(o) FROM Order o WHERE o.userId = :userId")
    Long countByUserId(@Param("userId") Long userId);

    /**
     * 查詢使用者指定狀態的訂單數量
     */
    Long countByUserIdAndStatus(Long userId, Order.OrderStatus status);

    // ========== 管理員專用方法 ==========

    /**
     * 管理員查詢所有訂單
     */
    List<Order> findAllByOrderByOrderDateDesc();

    /**
     * 管理員查詢所有訂單（分頁）
     */
    Page<Order> findAllByOrderByOrderDateDesc(Pageable pageable);

    /**
     * 管理員根據狀態查詢所有訂單
     */
    List<Order> findByStatusOrderByOrderDateDesc(Order.OrderStatus status);

    /**
     * 管理員根據狀態查詢所有訂單（分頁）
     */
    Page<Order> findByStatusOrderByOrderDateDesc(Order.OrderStatus status, Pageable pageable);

    /**
     * 管理員查詢系統訂單統計
     */
    @Query("SELECT COUNT(o) FROM Order o")
    Long countAllOrders();

    /**
     * 管理員查詢指定狀態的訂單數量
     */
    Long countByStatus(Order.OrderStatus status);
}
