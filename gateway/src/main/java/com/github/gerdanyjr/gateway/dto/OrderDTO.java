package com.github.gerdanyjr.gateway.dto;

import java.time.LocalDateTime;
import java.util.List;

public record OrderDTO(
        Long id,
        String customerName,
        LocalDateTime orderDate,
        List<Item> itens
) {
    public record Item(Long id, Long productId) {
    }
}
