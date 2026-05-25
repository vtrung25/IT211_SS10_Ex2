package com.example.ss10ex02;

import com.example.ss10ex02.exception.BusinessException;
import com.example.ss10ex02.model.Order;
import com.example.ss10ex02.model.User;
import com.example.ss10ex02.model.UserAccount;
import com.example.ss10ex02.repository.OrderRepository;
import com.example.ss10ex02.repository.UserAccountRepository;
import com.example.ss10ex02.repository.UserRepository;
import com.example.ss10ex02.service.PaymentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class Ss10Ex02ApplicationTests {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private OrderRepository orderRepository;

    private User alice;
    private User bob;
    private UserAccount aliceAccount;
    private Order aliceOrder;

    @BeforeEach
    void setUp() {
        // Clear H2 DB for clean run
        orderRepository.deleteAll();
        userAccountRepository.deleteAll();
        userRepository.deleteAll();

        // Create mock users
        alice = paymentService.createUser("alice", "alice@example.com");
        bob = paymentService.createUser("bob", "bob@example.com");

        // Create accounts
        aliceAccount = paymentService.createAccount(alice.getId(), 5000.0);

        // Create order
        aliceOrder = paymentService.createOrder(alice.getId(), 2000.0);
    }

    @Test
    void testCreateUserSuccess() {
        User user = paymentService.createUser("charlie", "charlie@example.com");
        assertThat(user).isNotNull();
        assertThat(user.getId()).isNotNull();
        assertThat(user.getUsername()).isEqualTo("charlie");
    }

    @Test
    void testCreateAccountSuccess() {
        UserAccount account = paymentService.createAccount(bob.getId(), 10000.0);
        assertThat(account).isNotNull();
        assertThat(account.getBalance()).isEqualTo(10000.0);
        assertThat(account.getUser().getId()).isEqualTo(bob.getId());
    }

    @Test
    void testCreateOrderSuccess() {
        Order order = paymentService.createOrder(bob.getId(), 1500.0);
        assertThat(order).isNotNull();
        assertThat(order.getTotalAmount()).isEqualTo(1500.0);
        assertThat(order.getStatus()).isEqualTo("PENDING");
    }

    @Test
    void testPaymentSuccess() {
        // Alice pays her order of 2000.0 with her balance of 5000.0
        paymentService.pay(aliceOrder.getId(), alice.getId(), 2000.0);

        // Check order status is PAID
        Order updatedOrder = orderRepository.findById(aliceOrder.getId()).orElseThrow();
        assertThat(updatedOrder.getStatus()).isEqualTo("PAID");

        // Check account balance is updated (5000.0 - 2000.0 = 3000.0)
        UserAccount updatedAccount = userAccountRepository.findByUserId(alice.getId()).orElseThrow();
        assertThat(updatedAccount.getBalance()).isEqualTo(3000.0);
    }

    @Test
    void testPaymentUserNotFound() {
        // Try paying with non-existing user ID
        assertThrows(BusinessException.class, () -> 
            paymentService.pay(aliceOrder.getId(), 999L, 2000.0)
        );
    }

    @Test
    void testPaymentOrderNotFound() {
        // Try paying with non-existing order ID
        assertThrows(BusinessException.class, () -> 
            paymentService.pay(999L, alice.getId(), 2000.0)
        );
    }

    @Test
    void testPaymentOrderNotOwnedByUser() {
        // Bob tries paying Alice's order
        assertThrows(BusinessException.class, () -> 
            paymentService.pay(aliceOrder.getId(), bob.getId(), 2000.0)
        );
    }

    @Test
    void testPaymentOrderAlreadyPaid() {
        // Alice pays first time (succeeds)
        paymentService.pay(aliceOrder.getId(), alice.getId(), 2000.0);

        // Alice tries paying second time (fails)
        assertThrows(BusinessException.class, () -> 
            paymentService.pay(aliceOrder.getId(), alice.getId(), 2000.0)
        );
    }

    @Test
    void testPaymentInsufficientBalance() {
        // Alice's balance is 5000.0, but try to pay 6000.0
        assertThrows(BusinessException.class, () -> 
            paymentService.pay(aliceOrder.getId(), alice.getId(), 6000.0)
        );
    }

    @Test
    void testPaymentSystemErrorSimulatedRollback() {
        // Try to pay with amount = 9999.0 which throws RuntimeException
        assertThrows(RuntimeException.class, () -> 
            paymentService.pay(aliceOrder.getId(), alice.getId(), 9999.0)
        );

        // Verify rollback: Order should still be PENDING
        Order updatedOrder = orderRepository.findById(aliceOrder.getId()).orElseThrow();
        assertThat(updatedOrder.getStatus()).isEqualTo("PENDING");

        // Verify rollback: Account balance should still be 5000.0
        UserAccount updatedAccount = userAccountRepository.findByUserId(alice.getId()).orElseThrow();
        assertThat(updatedAccount.getBalance()).isEqualTo(5000.0);
    }
}
