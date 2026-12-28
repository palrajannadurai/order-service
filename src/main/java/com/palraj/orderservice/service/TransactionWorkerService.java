package com.palraj.orderservice.service;

import com.palraj.orderservice.common.exception.ResourceNotFoundException;
import com.palraj.orderservice.models.Product;
import com.palraj.orderservice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionWorkerService {

    private final ProductRepository productRepository;

    @Transactional(propagation = Propagation.REQUIRED)
    public void updateProduct(Long productId) {
        String txName = TransactionSynchronizationManager.getCurrentTransactionName();
        Object txStatus = TransactionAspectSupport.currentTransactionStatus();
        /* Logging the object identity hash confirms if two methods share the exact same transaction instance */
        log.info("Tx Name: {}, Tx Instance ID: {}", txName, System.identityHashCode(txStatus));
        Product product = productRepository
                .findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));
        product.setPrice(new BigDecimal("50000"));
        productRepository.saveAndFlush(product);
        throw new RuntimeException("Inner txn failed");
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateProductRequiredNew(Long productId) {
        Product product = productRepository
                .findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));
        product.setPrice(new BigDecimal("80000"));
        productRepository.saveAndFlush(product);
    }
}
