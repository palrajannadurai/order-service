
package com.palraj.orderservice.service;

import com.palraj.orderservice.models.Customer;
import com.palraj.orderservice.models.Order;
import com.palraj.orderservice.repository.OrderRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@Service
public class JPALearningService {

    private final OrderRepository orderRepository;

    @PersistenceContext
    private final EntityManager entityManager;

    public JPALearningService(EntityManager entityManager, OrderRepository orderRepository) {
        this.entityManager = entityManager;
        this.orderRepository = orderRepository;
    }

    /* =========================================================
       1. ENTITY LIFECYCLE
       ========================================================= */

    @Transactional
    public Map<String, Object> demonstrateLifecycle(Long orderId) {

        Map<String, Object> result = new LinkedHashMap<>();

        /* STEP 1: Fetch entity */
        Order order = entityManager.find(Order.class, orderId);

        if (order == null) {
            throw new IllegalArgumentException("Order not found: " + orderId);
        }

        log.info("STEP 1: Entity fetched. Managed: {}", entityManager.contains(order));
        result.put("step1", entityManager.contains(order));

        /* STEP 2: Modify managed entity */
        order.setTotalAmount(new BigDecimal("2000.00"));

        log.info("STEP 2: Updated order amount: {}", order.getTotalAmount());
        result.put("step2", order.getTotalAmount());

        /* STEP 3: Flush */
        entityManager.flush();

        log.info("STEP 3: First flush completed");
        result.put("step3", "First flush completed");

        /* STEP 4: Detach */
        entityManager.detach(order);

        log.info("STEP 4: Entity detached. Managed: {}", entityManager.contains(order));
        result.put("step4", entityManager.contains(order));

        /* STEP 5: Modify detached entity */
        order.setTotalAmount(new BigDecimal("3000.00"));

        log.info("STEP 5: Modified detached entity: {}", order.getTotalAmount());
        result.put("step5", order.getTotalAmount());

        /* STEP 6: Merge */
        Order mergedOrder = entityManager.merge(order);

        log.info("STEP 6: Original managed: {}, Merged managed: {}",
                entityManager.contains(order),
                entityManager.contains(mergedOrder));

        result.put("step6", Map.of(
                "originalManaged", entityManager.contains(order),
                "mergedManaged", entityManager.contains(mergedOrder)
        ));

        /* STEP 7: Flush */
        entityManager.flush();

        log.info("STEP 7: Second flush completed");
        result.put("step7", "Second flush completed");

        return result;
    }

    /* =========================================================
       2. ENTITY MANAGER CONTAINS
       ========================================================= */

    @Transactional
    public Map<String, Object> demonstrateContains(Long orderId) {

        Map<String, Object> result = new LinkedHashMap<>();

        Order order = entityManager.find(Order.class, orderId);

        /* STEP 1: Check managed state */
        result.put("step1", entityManager.contains(order));

        log.info("STEP 1: Entity managed: {}", entityManager.contains(order));

        /* STEP 2: Detach */
        entityManager.detach(order);

        result.put("step2", entityManager.contains(order));

        log.info("STEP 2: Entity managed after detach: {}", entityManager.contains(order));

        return result;
    }

    /* =========================================================
       3. DETACH VS CLEAR
       ========================================================= */

    @Transactional
    public Map<String, Object> demonstrateDetachVsClear(Long orderId1, Long orderId2) {

        Map<String, Object> result = new LinkedHashMap<>();

        /* STEP 1: Fetch two entities */
        Order order1 = entityManager.find(Order.class, orderId1);
        Order order2 = entityManager.find(Order.class, orderId2);

        result.put("step1", Map.of(
                "order1Managed", entityManager.contains(order1),
                "order2Managed", entityManager.contains(order2)
        ));

        /* STEP 2: Detach only order1 */
        entityManager.detach(order1);

        log.info("STEP 2: Order1 managed: {}, Order2 managed: {}",
                entityManager.contains(order1),
                entityManager.contains(order2));

        result.put("step2", Map.of(
                "order1Managed", entityManager.contains(order1),
                "order2Managed", entityManager.contains(order2)
        ));

        /* STEP 3: Clear entire persistence context */
        entityManager.clear();

        log.info("STEP 3: Order1 managed: {}, Order2 managed: {}",
                entityManager.contains(order1),
                entityManager.contains(order2));

        result.put("step3", Map.of(
                "order1Managed", entityManager.contains(order1),
                "order2Managed", entityManager.contains(order2)
        ));

        return result;
    }

    /* =========================================================
       4. REFRESH
       ========================================================= */

    @Transactional
    public Map<String, Object> demonstrateRefresh(Long orderId) {

        Map<String, Object> result = new LinkedHashMap<>();

        /* STEP 1: Fetch entity */
        Order order = entityManager.find(Order.class, orderId);

        log.info("STEP 1: Database value loaded: {}", order.getTotalAmount());

        result.put("step1", order.getTotalAmount());

        /* STEP 2: Modify entity in memory */
        order.setTotalAmount(new BigDecimal("5000.00"));

        log.info("STEP 2: Modified in-memory value: {}", order.getTotalAmount());

        result.put("step2", order.getTotalAmount());

        /* STEP 3: Refresh entity from database */
        entityManager.refresh(order);

        log.info("STEP 3: Value after refresh: {}", order.getTotalAmount());

        result.put("step3", order.getTotalAmount());

        return result;
    }

    /* =========================================================
       5. PERSIST VS MERGE
       ========================================================= */

    @Transactional
    public Map<String, Object> demonstratePersistVsMerge(Long orderId) {

        Map<String, Object> result = new LinkedHashMap<>();

        /* STEP 1: Create new entity */
        Order newOrder = new Order();

        newOrder.setCustomer(new Customer());
        newOrder.setTotalAmount(new BigDecimal("1500.00"));

        /* STEP 2: Persist new entity */
        entityManager.persist(newOrder);

        log.info("STEP 2: New entity managed: {}", entityManager.contains(newOrder));

        result.put("step2", Map.of(
                "id", newOrder.getId(),
                "managed", entityManager.contains(newOrder)
        ));

        /* STEP 3: Fetch existing entity */
        Order existingOrder = entityManager.find(Order.class, orderId);

        /* STEP 4: Detach existing entity */
        entityManager.detach(existingOrder);

        /* STEP 5: Modify detached entity */
        existingOrder.setTotalAmount(new BigDecimal("7000.00"));

        /* STEP 6: Merge detached entity */
        Order mergedOrder = entityManager.merge(existingOrder);

        log.info("STEP 6: Original managed: {}, Merged managed: {}",
                entityManager.contains(existingOrder),
                entityManager.contains(mergedOrder));

        result.put("step6", Map.of(
                "originalManaged", entityManager.contains(existingOrder),
                "mergedManaged", entityManager.contains(mergedOrder),
                "mergedAmount", mergedOrder.getTotalAmount()
        ));

        entityManager.flush();

        return result;
    }

    /* =========================================================
       6. REMOVE
       ========================================================= */

    @Transactional
    public Map<String, Object> demonstrateRemove(Long orderId) {

        Map<String, Object> result = new LinkedHashMap<>();

        /* STEP 1: Fetch entity */
        Order order = entityManager.find(Order.class, orderId);

        result.put("step1", entityManager.contains(order));

        /* STEP 2: Mark entity for removal */
        entityManager.remove(order);

        log.info("STEP 2: Entity marked for removal");

        result.put("step2", entityManager.contains(order));

        /* STEP 3: Flush deletion */
        entityManager.flush();

        log.info("STEP 3: Delete SQL synchronized");

        result.put("step3", "Delete SQL synchronized");

        return result;
    }

}
