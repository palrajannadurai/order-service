package com.palraj.orderservice.controller;

import com.palraj.orderservice.service.JPALearningService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/learning")
@AllArgsConstructor
public class JPALearningController {

    private final JPALearningService learningService;

    @GetMapping("/orders/{orderId}/lifecycle")
    public Map<String, Object> demonstrateLifeCycle(@PathVariable Long orderId) {
        return learningService.demonstrateLifecycle(orderId);
    }
}
