package com.github.gerdanyjr.gateway.controller;

import com.github.gerdanyjr.gateway.dto.OrderResponse;
import com.github.gerdanyjr.gateway.service.OrderSummaryComposer;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
@RestController
@RequestMapping("api/v1/order-summary")
public class OrderSummaryController {
    private final OrderSummaryComposer orderSummaryComposer;

    @GetMapping("/{orderId}")
    public Mono<OrderResponse> getOrderSummary(@PathVariable Long orderId) {
        return orderSummaryComposer.getOrderSummary(orderId);
    }
}
