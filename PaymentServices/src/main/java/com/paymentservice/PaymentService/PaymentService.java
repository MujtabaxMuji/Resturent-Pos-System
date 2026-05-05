package com.paymentservice.PaymentService;

import com.paymentservice.Dto.PaymentDto;
import com.paymentservice.Dto.PaymentEvent;
import com.paymentservice.Entity.Payment;

import java.util.List;

public interface PaymentService {

    Payment createPayment(PaymentDto dto);
    List<Payment> getAllPayment();
    void deletePayment(Long orderId);
}