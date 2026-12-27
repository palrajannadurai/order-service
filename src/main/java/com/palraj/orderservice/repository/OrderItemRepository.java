package com.palraj.orderservice.repository;

import com.palraj.orderservice.models.Customer;
import com.palraj.orderservice.models.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {}
