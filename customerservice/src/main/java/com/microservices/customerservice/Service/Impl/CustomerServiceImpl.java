package com.microservices.customerservice.Service.Impl;

import com.microservices.customerservice.RabbitMq.CustomerProducer;
import com.microservices.customerservice.Service.CustomerService;
import com.microservices.customerservice.dto.CustomerEvent;
import com.microservices.customerservice.entity.Customers;
import com.microservices.customerservice.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerProducer customerProducer;

    @Override
    @Transactional
    public Customers createCustomer(Customers customers) {

        customerRepository.findByEmail(customers.getEmail())
                .ifPresent(c -> {
                    throw new RuntimeException("Customer already exists with email: " + customers.getEmail());
                });

        Customers savedCustomer = customerRepository.save(customers);

        sendRabbitMqEvent(savedCustomer, "CREATE");

        return savedCustomer;
    }

    @Override
    @Transactional
    public Customers updateCustomer(Customers customers) {

        Customers existingCustomer = customerRepository.findById(customers.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        existingCustomer.setName(customers.getName());
        existingCustomer.setEmail(customers.getEmail());
        existingCustomer.setPhone(customers.getPhone());

        Customers updatedCustomer = customerRepository.save(existingCustomer);

        sendRabbitMqEvent(updatedCustomer, "UPDATE");

        return updatedCustomer;
    }

    @Override
    public Customers getCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
    }

    @Override
    public List<Customers> getAllCustomer() {
        return customerRepository.findAll();
    }

    @Override
    @Transactional
    public void deleteCustomer(Long id) {

        Customers customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        customerRepository.delete(customer);

        sendRabbitMqEvent(customer, "DELETE");
    }

    private void sendRabbitMqEvent(Customers customer, String action) {
        try {
            CustomerEvent event = new CustomerEvent();
            event.setCustomerId(customer.getCustomerId());
            event.setName(customer.getName());
            event.setEmail(customer.getEmail());
            event.setPhone(customer.getPhone());
            event.setAction(action);

            customerProducer.sendToCustomer(event);

            System.out.println("RabbitMq Event Sent: " + action);

        } catch (Exception e) {
            System.err.println("RabbitMq Error (" + action + "): " + e.getMessage());
        }
    }
}