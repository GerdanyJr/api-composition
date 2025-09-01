package com.github.gerdanyjr.products_ms.service;

import com.github.gerdanyjr.products_ms.entity.Product;
import com.github.gerdanyjr.products_ms.repository.ProductRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    @Transactional(rollbackFor = Exception.class)
    public Product save(Product product) {
        return productRepository.save(product);
    }

    public List<Product> findAllByIds(List<Long> ids) {
        return productRepository.findAllById(ids);
    }
}
