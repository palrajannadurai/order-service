package com.palraj.orderservice.repository;

import com.palraj.orderservice.models.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {}
