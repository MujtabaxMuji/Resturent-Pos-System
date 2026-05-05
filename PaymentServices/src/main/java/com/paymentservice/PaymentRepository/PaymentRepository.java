package com.paymentservice.PaymentRepository;

import com.paymentservice.Entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    void deleteByOrderId(Long orderId);
}