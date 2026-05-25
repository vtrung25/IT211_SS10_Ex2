package com.example.ss10ex02.controller;

import com.example.ss10ex02.dto.UserRequest;
import com.example.ss10ex02.model.User;
import com.example.ss10ex02.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody UserRequest request) {
        User user = paymentService.createUser(request.getUsername(), request.getEmail());
        return new ResponseEntity<>(user, HttpStatus.CREATED);
    }
}
