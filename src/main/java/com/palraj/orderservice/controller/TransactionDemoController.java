package com.palraj.orderservice.controller;

import com.palraj.orderservice.service.TransactionDemoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionDemoController {

    private final TransactionDemoService transactionDemoService;

    @PutMapping("/required/{outerId}/{innerId}")
    public ResponseEntity<String> testRequired(@PathVariable Long outerId, @PathVariable Long innerId) {
        transactionDemoService.execute(outerId, innerId);
        return ResponseEntity.ok("Transaction completed");
    }

    @PutMapping("/requires-new/{outerId}/{innerId}")
    public ResponseEntity<String> testRequiredNew(@PathVariable Long outerId, @PathVariable Long innerId) {
        transactionDemoService.executeRequiresNew(outerId, innerId);
        return ResponseEntity.ok("Transaction completed");
    }

}
