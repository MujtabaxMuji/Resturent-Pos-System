package com.microservices.customerservice.Service;

import com.microservices.customerservice.entity.Customers;

import java.util.List;

public interface CustomerService {
    Customers createCustomer(Customers customers);
    Customers updateCustomer(Customers customers);
    Customers getCustomerById(Long id);
    List<Customers> getAllCustomer();
    void deleteCustomer(Long id);
}
