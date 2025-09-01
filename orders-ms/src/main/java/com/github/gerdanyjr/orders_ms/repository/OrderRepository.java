package com.github.gerdanyjr.orders_ms.repository;

import com.github.gerdanyjr.orders_ms.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
}
