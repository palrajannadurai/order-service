package com.palraj.orderservice.service;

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
public class TransactionDemoService {

    private final ProductRepository productRepository;
    private final TransactionWorkerService workerService;

    @Transactional(propagation = Propagation.REQUIRED)
    public void execute(Long outerProductId, Long innerProductId) {
        /* Outer transaction operation */
        String txName = TransactionSynchronizationManager.getCurrentTransactionName();
        Object txStatus = TransactionAspectSupport.currentTransactionStatus();
        /* Logging the object identity hash confirms if two methods share the exact same transaction instance */
        log.info("Tx Name: {}, Tx Instance ID: {}", txName, System.identityHashCode(txStatus));
        Product product = productRepository.findById(outerProductId).orElseThrow();
        product.setPrice(new BigDecimal("60000"));
        productRepository.saveAndFlush(product);
        /* Calling another spring managed bean*/
        try {
            workerService.updateProduct(innerProductId);
        } catch (RuntimeException e) {
            System.out.println("Exception caught in outer service");
        }
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void executeRequiresNew(Long outerProductId, Long innerProductId) {
        /* T1 starts */
        Product outerProduct = productRepository.findById(outerProductId).orElseThrow();
        outerProduct.setPrice(new BigDecimal("70000"));
        productRepository.saveAndFlush(outerProduct);
        /* Calling another spring managed bean*/
        /* T1 suspended, T2 starts */
        workerService.updateProductRequiredNew(innerProductId);
        /* T2 commited, T1 resumes */
        throw new RuntimeException("Outer Transaction Failed.");
    }
}
