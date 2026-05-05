package com.paymentservice.PaymentService.PaymentServiceImpl;

import com.paymentservice.Dto.PaymentDto;
import com.paymentservice.Dto.PaymentEvent;
import com.paymentservice.Entity.Payment;
import com.paymentservice.PaymentRepository.PaymentRepository;
import com.paymentservice.PaymentService.PaymentService;
import com.paymentservice.RabbitMQ.PaymentProducer;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository repository;
    private final PaymentProducer producer;

    public PaymentServiceImpl(PaymentRepository repository, PaymentProducer producer) {
        this.repository = repository;
        this.producer = producer;
    }

    @Override
    public Payment createPayment(PaymentDto dto) {

        Payment payment = new Payment();
        payment.setAmount(dto.getAmount());
        payment.setStatus(dto.getStatus());
        payment.setPaymentTime(LocalDateTime.now());
        payment.setOrderId(dto.getOrderId());

        Payment saved = repository.save(payment);

        //Convert dto to event
        PaymentEvent event = new PaymentEvent();
        event.setOrderId(saved.getOrderId());
        event.setAmount(saved.getAmount());
        event.setStatus(saved.getStatus());

        producer.sendPaymentEvent(event);



        return saved;
    }

    @Override
    public List<Payment> getAllPayment() {
        return repository.findAll();
    }

    @Override
    public void deletePayment(Long orderId) {
        repository.deleteByOrderId(orderId);
    }
}