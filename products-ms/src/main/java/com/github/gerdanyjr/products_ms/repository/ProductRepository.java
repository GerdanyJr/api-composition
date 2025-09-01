package com.github.gerdanyjr.products_ms.repository;

import com.github.gerdanyjr.products_ms.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
