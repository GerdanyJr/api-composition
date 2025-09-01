package com.github.gerdanyjr.gateway.dto;

import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        String customerName,
        LocalDateTime orderDate,
        List<ProductDTO> itens
) {
}
