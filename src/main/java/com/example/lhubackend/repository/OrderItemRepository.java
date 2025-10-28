package com.example.lhubackend.repository;

import com.example.lhubackend.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    /**
     * 根據訂單ID查詢訂單項目
     */
    List<OrderItem> findByOrderIdOrderByOrderItemId(Long orderId);

    /**
     * 根據ISBN查詢訂單項目
     */
    List<OrderItem> findByIsbn(String isbn);

    /**
     * 查詢指定書籍的總訂購數量
     */
    @Query("SELECT COALESCE(SUM(oi.quantity), 0) FROM OrderItem oi WHERE oi.isbn = :isbn")
    Integer sumQuantityByIsbn(@Param("isbn") String isbn);

    /**
     * 查詢使用者的所有訂單項目
     */
    @Query("SELECT oi FROM OrderItem oi INNER JOIN Order o ON oi.orderId = o.orderId WHERE o.userId = :userId")
    List<OrderItem> findByUserId(@Param("userId") Long userId);
}
