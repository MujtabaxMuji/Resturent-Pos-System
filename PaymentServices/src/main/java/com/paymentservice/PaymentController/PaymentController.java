package com.paymentservice.PaymentController;

import com.paymentservice.Dto.PaymentDto;
import com.paymentservice.Entity.Payment;
import com.paymentservice.PaymentService.PaymentService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service){
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Payment> makePayment(@RequestBody PaymentDto dto){
        Payment payment = service.createPayment(dto);
        return ResponseEntity.ok(payment);
    }

    @GetMapping
    public ResponseEntity<List<Payment>> getAllPayment(){
        return ResponseEntity.ok(service.getAllPayment());
    }

    @GetMapping("/test")
    public ResponseEntity<String> test() {
        System.out.println("=====> PaymentServices has been hit! <=====");
        return ResponseEntity.ok("PaymentService working");
    }

    @DeleteMapping("/{orderId}")
    public ResponseEntity<String> deletePayment(@PathVariable Long orderId){
        service.deletePayment(orderId);
        return ResponseEntity.ok("Payment deleted successfully");
    }
}