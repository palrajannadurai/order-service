package com.palraj.orderservice.controller;

import com.palraj.orderservice.service.isolation.IsolationDemoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/isolation")
@RequiredArgsConstructor
public class IsolationDemoController {

    private final IsolationDemoService isolationDemoService;

    @PutMapping("/concurrent-update/{productId}")
    public ResponseEntity<String> testConcurrentUpdate(@PathVariable Long productId) throws Exception {
        isolationDemoService.testConcurrentUpdate(productId);
        return ResponseEntity.ok("Concurrent transaction experiment completed");
    }
}
