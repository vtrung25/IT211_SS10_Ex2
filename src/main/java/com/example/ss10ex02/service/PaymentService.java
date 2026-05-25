package com.example.ss10ex02.service;

import com.example.ss10ex02.model.Order;
import com.example.ss10ex02.model.User;
import com.example.ss10ex02.model.UserAccount;

public interface PaymentService {
    User createUser(String username, String email);
    UserAccount createAccount(Long userId, Double balance);
    Order createOrder(Long userId, Double totalAmount);
    void pay(Long orderId, Long userId, Double amount);
}
