package com.github.gerdanyjr.orders_ms.dto;

import java.util.List;

public record CreateOrderRequest(
        String customerName,
        List<Long> itens
) {
}
