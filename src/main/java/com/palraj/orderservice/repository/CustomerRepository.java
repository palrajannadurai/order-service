package com.palraj.orderservice.repository;

import com.palraj.orderservice.models.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository
    extends JpaRepository<Customer, Long> {}
