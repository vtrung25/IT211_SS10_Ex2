package com.example.ss10ex02.controller;

import com.example.ss10ex02.dto.AccountRequest;
import com.example.ss10ex02.model.UserAccount;
import com.example.ss10ex02.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<UserAccount> createAccount(@RequestBody AccountRequest request) {
        UserAccount account = paymentService.createAccount(request.getUserId(), request.getBalance());
        return new ResponseEntity<>(account, HttpStatus.CREATED);
    }
}
