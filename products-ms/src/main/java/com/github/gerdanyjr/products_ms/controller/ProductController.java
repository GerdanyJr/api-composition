package com.github.gerdanyjr.products_ms.controller;

import com.github.gerdanyjr.products_ms.entity.Product;
import com.github.gerdanyjr.products_ms.service.ProductService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@AllArgsConstructor
@RestController
@RequestMapping("api/v1/products")
public class ProductController {
    private final ProductService productService;

    @PostMapping
    public ResponseEntity<Product> createProduct(@RequestBody Product product) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.save(product));
    }

    @GetMapping
    public ResponseEntity<List<Product>> getProductsByIds(@RequestParam List<Long> ids) {
        return ResponseEntity.ok(productService.findAllByIds(ids));
    }
}
