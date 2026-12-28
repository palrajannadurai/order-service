
package com.palraj.orderservice.service.isolation;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Future;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;

@Slf4j
@Service
@RequiredArgsConstructor
public class IsolationDemoService {

    private final IsolationWorkerService workerService;
    private final TransactionCoordinator coordinator;

    public void testConcurrentUpdate(Long productId) throws Exception {

        CountDownLatch t1ReadCompleted = coordinator.createLatch(1);
        CountDownLatch t2UpdatedCompleted = coordinator.createLatch(1);
        Future<?> t1 = coordinator.submit(() -> {
            workerService.readTwice(productId, Isolation.SERIALIZABLE, t1ReadCompleted, t2UpdatedCompleted);
            return null;
        });

        Future<?> t2 = coordinator.submit(() -> {
            coordinator.await(t1ReadCompleted);
            workerService.updateProductPrice(productId, new BigDecimal("75000"));
            coordinator.signal(t2UpdatedCompleted);
            return null;
        });

        t1.get();
        t2.get();

        log.info("Concurrent experiment completed");
    }
}
