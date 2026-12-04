package com.prysh.payment_service.repository;

import com.prysh.payment_service.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentRepository extends JpaRepository<Long, Payment> {
    List<Payment> getPaymentsByOrderId(Long orderId);
}
