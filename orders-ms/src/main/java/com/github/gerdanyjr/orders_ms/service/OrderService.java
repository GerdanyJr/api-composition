package com.github.gerdanyjr.orders_ms.service;

import com.github.gerdanyjr.orders_ms.dto.CreateOrderRequest;
import com.github.gerdanyjr.orders_ms.entity.Order;
import com.github.gerdanyjr.orders_ms.entity.OrderItem;
import com.github.gerdanyjr.orders_ms.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;

    @Transactional(rollbackFor = Exception.class)
    public Order save(CreateOrderRequest request) {
        Order order = new Order();
        order.setOrderDate(LocalDateTime.now());
        order.setCustomerName(request.customerName());

        List<OrderItem> orderItems = request.itens()
                .stream()
                .map(itemId -> new OrderItem(null, order, itemId))
                .toList();

        order.setItens(orderItems);
        return orderRepository.save(order);
    }

    public Order findById(Long id) {
        return orderRepository.findById(id).orElseThrow(() -> new RuntimeException("Order not found"));
    }
}
