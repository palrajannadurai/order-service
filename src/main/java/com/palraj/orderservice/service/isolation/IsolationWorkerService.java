
package com.palraj.orderservice.service.isolation;

import com.palraj.orderservice.models.Product;
import com.palraj.orderservice.repository.ProductRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class IsolationWorkerService {

    private final PlatformTransactionManager transactionManager;
    private final ProductRepository productRepository;
    private final EntityManager entityManager;

    public <T> T executeInTransaction(Isolation isolation, TransactionCallback<T> callback) {

        TransactionTemplate template = new TransactionTemplate(transactionManager);
        template.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        template.setIsolationLevel(isolation.value());
        return template.execute(callback);
    }

    public void readTwice(Long productId, Isolation isolation,
                            CountDownLatch firstReadCompleted, CountDownLatch secondReadAllowed) {

        executeInTransaction(isolation, status -> {
            Product firstProduct = productRepository.findById(productId).orElseThrow();
            log.info("T1 First Read: {}", firstProduct.getPrice());
            firstReadCompleted.countDown();
            await(secondReadAllowed);
            Product secondProduct = productRepository.findById(productId).orElseThrow();
            entityManager.refresh(secondProduct);
            log.info("T1 Second Read: {}", secondProduct.getPrice());
            return null;
        });
    }

    public void updateProductPrice(Long productId, BigDecimal newPrice) {
        executeInTransaction(Isolation.SERIALIZABLE, status -> {
            Product product = productRepository.findById(productId).orElseThrow();
            product.setPrice(newPrice);
            productRepository.saveAndFlush(product);
            log.info("T2 Updated price: {}", newPrice);
            return null;
        });
    }

    private void await(CountDownLatch latch) {
        try {
            if (!latch.await(10, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Timed out waiting for concurrent transaction");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }
}
