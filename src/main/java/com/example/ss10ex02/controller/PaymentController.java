package com.example.ss10ex02.controller;

import com.example.ss10ex02.dto.PaymentRequest;
import com.example.ss10ex02.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/payment/pay")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> pay(@RequestBody PaymentRequest request) {
        paymentService.pay(request.getOrderId(), request.getUserId(), request.getAmount());
        
        Map<String, Object> response = new HashMap<>();
        response.put("status", HttpStatus.OK.value());
        response.put("message", "Thanh toán thành công");
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
