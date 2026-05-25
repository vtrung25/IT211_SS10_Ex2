package com.example.ss10ex02.service;

import com.example.ss10ex02.exception.BusinessException;
import com.example.ss10ex02.model.Order;
import com.example.ss10ex02.model.User;
import com.example.ss10ex02.model.UserAccount;
import com.example.ss10ex02.repository.OrderRepository;
import com.example.ss10ex02.repository.UserAccountRepository;
import com.example.ss10ex02.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl implements PaymentService {

    private final UserRepository userRepository;
    private final UserAccountRepository userAccountRepository;
    private final OrderRepository orderRepository;

    @Override
    @Transactional
    public User createUser(String username, String email) {
        try {
            if (username == null || username.trim().isEmpty()) {
                throw new BusinessException("Tên người dùng không được để trống");
            }
            if (email == null || email.trim().isEmpty()) {
                throw new BusinessException("Email không được để trống");
            }
            
            User user = User.builder()
                    .username(username)
                    .email(email)
                    .build();
            User savedUser = userRepository.save(user);
            log.info("Tạo người dùng thành công: ID = {}, Username = {}, Email = {}", savedUser.getId(), username, email);
            return savedUser;
        } catch (BusinessException e) {
            log.warn("Tạo người dùng thất bại (Lỗi nghiệp vụ): {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Tạo người dùng thất bại (Lỗi hệ thống): email hoặc username có thể đã tồn tại", e);
            throw e;
        }
    }

    @Override
    @Transactional
    public UserAccount createAccount(Long userId, Double balance) {
        try {
            if (balance == null || balance < 0) {
                throw new BusinessException("Số dư tài khoản không hợp lệ hoặc nhỏ hơn 0");
            }
            
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new BusinessException("Không tìm thấy người dùng với ID: " + userId));

            if (userAccountRepository.findByUserId(userId).isPresent()) {
                throw new BusinessException("Tài khoản thanh toán cho người dùng ID " + userId + " đã tồn tại");
            }

            UserAccount account = UserAccount.builder()
                    .user(user)
                    .balance(balance)
                    .build();
            UserAccount savedAccount = userAccountRepository.save(account);
            log.info("Khởi tạo tài khoản thanh toán thành công cho User ID = {}: Account ID = {}, Số dư = {}", 
                    userId, savedAccount.getId(), balance);
            return savedAccount;
        } catch (BusinessException e) {
            log.warn("Khởi tạo tài khoản thất bại (Lỗi nghiệp vụ): {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Khởi tạo tài khoản thất bại (Lỗi hệ thống): Lỗi lưu trữ DB cho User ID = {}", userId, e);
            throw e;
        }
    }

    @Override
    @Transactional
    public Order createOrder(Long userId, Double totalAmount) {
        try {
            if (totalAmount == null || totalAmount <= 0) {
                throw new BusinessException("Giá trị đơn hàng phải lớn hơn 0");
            }

            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new BusinessException("Không tìm thấy người dùng với ID: " + userId));

            Order order = Order.builder()
                    .user(user)
                    .totalAmount(totalAmount)
                    .status("PENDING")
                    .build();
            Order savedOrder = orderRepository.save(order);
            log.info("Tạo đơn hàng thành công cho User ID = {}: Order ID = {}, Tổng tiền = {}, Trạng thái = PENDING", 
                    userId, savedOrder.getId(), totalAmount);
            return savedOrder;
        } catch (BusinessException e) {
            log.warn("Tạo đơn hàng thất bại (Lỗi nghiệp vụ): {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Tạo đơn hàng thất bại (Lỗi hệ thống): Lỗi lưu trữ DB cho User ID = {}", userId, e);
            throw e;
        }
    }

    @Override
    @Transactional
    public void pay(Long orderId, Long userId, Double amount) {
        try {
            log.info("Bắt đầu xử lý thanh toán: Order ID = {}, User ID = {}, Số tiền = {}", orderId, userId, amount);

            // Giả lập lỗi kết nối DB khi amount = 9999
            if (amount != null && amount == 9999.0) {
                throw new RuntimeException("Đứt kết nối DB");
            }

            if (orderId == null) {
                throw new BusinessException("ID đơn hàng không được để trống");
            }
            if (userId == null) {
                throw new BusinessException("ID người dùng không được để trống");
            }
            if (amount == null || amount <= 0) {
                throw new BusinessException("Số tiền thanh toán phải lớn hơn 0");
            }

            // 1. Kiểm tra người dùng
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new BusinessException("Không tìm thấy người dùng với ID: " + userId));

            // 2. Kiểm tra đơn hàng
            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new BusinessException("Không tìm thấy đơn hàng với ID: " + orderId));

            // 3. Kiểm tra quyền sở hữu Order
            if (!order.getUser().getId().equals(userId)) {
                throw new BusinessException("Đơn hàng ID " + orderId + " không thuộc về người dùng ID " + userId);
            }

            // 4. Kiểm tra trạng thái PAID
            if ("PAID".equalsIgnoreCase(order.getStatus())) {
                throw new BusinessException("Đơn hàng ID " + orderId + " đã được thanh toán (PAID) trước đó");
            }

            // 5. Kiểm tra tài khoản thanh toán
            UserAccount account = userAccountRepository.findByUserId(userId)
                    .orElseThrow(() -> new BusinessException("Người dùng ID " + userId + " chưa khởi tạo tài khoản thanh toán"));

            // 6. Kiểm tra số dư tài khoản
            if (account.getBalance() < amount) {
                throw new BusinessException("Số dư tài khoản không đủ để thanh toán. Số dư hiện tại: " 
                        + account.getBalance() + ", Số tiền thanh toán: " + amount);
            }

            // 7. Thực hiện trừ tiền và cập nhật trạng thái đơn hàng
            account.setBalance(account.getBalance() - amount);
            order.setStatus("PAID");

            userAccountRepository.save(account);
            orderRepository.save(order);

            log.info("Thanh toán thành công! Order ID = {}, User ID = {}, Số tiền đã trừ = {}, Số dư mới = {}, Trạng thái đơn hàng = PAID", 
                    orderId, userId, amount, account.getBalance());

        } catch (BusinessException e) {
            log.warn("Thanh toán thất bại (Lỗi nghiệp vụ) - Order ID = {}, User ID = {}, Amount = {}: {}", 
                    orderId, userId, amount, e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Thanh toán thất bại (Lỗi hệ thống) - Order ID = {}, User ID = {}, Amount = {}: Xảy ra Exception nghiêm trọng trong quá trình xử lý", 
                    orderId, userId, amount, e);
            throw e;
        }
    }
}
