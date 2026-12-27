package com.palraj.orderservice.service;

import com.palraj.orderservice.common.exception.ResourceNotFoundException;
import com.palraj.orderservice.models.Product;
import com.palraj.orderservice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    public Product getProduct(Long id) {
    return productRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product updateProduct(Long id, Product req) {
        Product product = this.getProduct(id);
        product.setName(req.getName());
        product.setPrice(req.getPrice());
        product.setAvailableStock(req.getAvailableStock());
        return productRepository.save(product);
    }

    public void delete(Long id) {
        productRepository.delete(getProduct(id));
    }

    @Transactional()
    public void updatePriceAndFail(Long id, BigDecimal newPrice) {
        Product p = productRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Product not found: " + id));
        p.setPrice(newPrice);
        productRepository.saveAndFlush(p);
        /* Mark the current txn status to rollback. */
        /*TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();*/
    }
}
