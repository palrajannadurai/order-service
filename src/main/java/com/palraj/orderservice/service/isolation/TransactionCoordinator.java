package com.palraj.orderservice.service.isolation;

import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.*;


/*
* T1                        T2
* |                          |
* | Read product             |
* |                          |
* | Signal latch             |
* |------------------------->|
* |                          |
* | Wait                     | Update product
* |                          |
* |                          | Commit
* |                          |
* |<-------------------------|
* | Continue reading         |
*
* */

/* This class will help to coordinate the transaction like above...*/
@Service
public class TransactionCoordinator {
    /* Manages worker threads. Creates two reusable threads */
    private final ExecutorService executorService = Executors.newFixedThreadPool(2);

    /*
     *  Callable: Executes a task and can return a result
     *  Future: Retrieves the result or exception
     * */
    public <T> Future<T> submit(Callable<T> task) {
        return executorService.submit(task);
    }

    /* Coordinates execution order */
    public CountDownLatch createLatch(int count) {
        return new CountDownLatch(count);
    }

    /* Blocks until the latch reaches zero */
    public void await(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Thread interrupted while waiting", e);
        }
    }

    public void signal(CountDownLatch latch) {
        /* Decrements the latch */
        latch.countDown();
    }

    @PreDestroy /* Shuts down the executor when the Spring bean is destroyed */
    public void shutdown() {
        executorService.shutdown();
    }
}
