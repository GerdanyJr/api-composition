package com.github.gerdanyjr.gateway.service;

import com.github.gerdanyjr.gateway.client.OrderSummaryClient;
import com.github.gerdanyjr.gateway.dto.OrderDTO;
import com.github.gerdanyjr.gateway.dto.OrderResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderSummaryComposer {
    private final OrderSummaryClient orderSummaryClient;

    public Mono<OrderResponse> getOrderSummary(Long orderId) {
        return orderSummaryClient
                .getOrder(orderId)
                .mapNotNull(ResponseEntity::getBody)
                .flatMap(orderDTO -> {
                    List<Long> productIds = orderDTO.itens()
                            .stream()
                            .map(OrderDTO.Item::productId)
                            .toList();

                    return orderSummaryClient
                            .getProducts(productIds)
                            .collectList()
                            .map(productsList -> new OrderResponse(
                                    orderId,
                                    orderDTO.customerName(),
                                    orderDTO.orderDate(),
                                    productsList
                            ));
                });
    }
}
