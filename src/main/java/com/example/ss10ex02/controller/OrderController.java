package com.example.ss10ex02.controller;

import com.example.ss10ex02.dto.OrderRequest;
import com.example.ss10ex02.model.Order;
import com.example.ss10ex02.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody OrderRequest request) {
        Order order = paymentService.createOrder(request.getUserId(), request.getTotalAmount());
        return new ResponseEntity<>(order, HttpStatus.CREATED);
    }
}
