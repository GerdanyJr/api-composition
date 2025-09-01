package com.github.gerdanyjr.orders_ms.repository;

import com.github.gerdanyjr.orders_ms.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}
