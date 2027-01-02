package com.palraj.orderservice.service;

import com.palraj.orderservice.dto.OrderResponse;
import com.palraj.orderservice.enums.OrderStatus;
import com.palraj.orderservice.models.Customer;
import com.palraj.orderservice.models.Order;
import com.palraj.orderservice.repository.OrderRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@AllArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    @PersistenceContext
    private final EntityManager entityManager;

    /* Inside transaction if the managed entity state is changed, Dirty checking detect the changes and updates it. */
    @Transactional
    public Order createOrder(Long customerId, BigDecimal totalAmount, OrderStatus status) {
        /* When the constructor is called the entity state is transient */
        Order order = new Order();
        order.setCustomer(new Customer());
        order.setTotalAmount(totalAmount);
        order.setStatus(status);
        /* When the order class is saved and return the entity moved to managed stats */
        return orderRepository.save(order);
    }

    @Transactional
    public void demonstrateLifeCycle() {
        /* STEP 1: TRANSIENT*/
        Order order = new Order();

        order.setCustomer(new Customer());
        order.setTotalAmount(new BigDecimal("1500.00"));
        order.setStatus(OrderStatus.CREATED);

        /* STEP 2: MANAGED */
        orderRepository.save(order);

        /* STEP 3: MODIFY MANAGED ENTITY */
        order.setTotalAmount(new BigDecimal("2000.00"));

        /* STEP 4: DETACHED */
        entityManager.detach(order);

        /* STEP 5: MODIFY DETACHED ENTITY */
        order.setTotalAmount(new BigDecimal("2500.00"));
    }

//    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        return new OrderResponse(
                order.getId(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getCustomer().getName()
        );
    }
}
