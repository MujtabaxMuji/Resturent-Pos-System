package com.microservices.customerservice.Controller;

import com.microservices.customerservice.Service.CustomerService;
import com.microservices.customerservice.dto.CustomerDto;
import com.microservices.customerservice.entity.Customers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @PostMapping("/MUJI")
    public ResponseEntity<Customers> createCustomer(@RequestBody CustomerDto customer){
        Customers customers= new Customers();
        customers.setName(customer.getName());
        customers.setEmail(customer.getEmail());
        customers.setPhone(customer.getPhone());

        Customers sCustomer = customerService.createCustomer(customers);
        return new ResponseEntity<>(sCustomer, HttpStatus.CREATED);
    }
    @PutMapping("/{id}")
    public ResponseEntity<Customers> updateCustomer(@RequestBody CustomerDto customerD,
                                                    @PathVariable Long id){
        Customers customers= new Customers();
        customers.setCustomerId(id);
        customers.setName(customerD.getName());
        customers.setEmail(customerD.getEmail());
        customers.setPhone(customerD.getPhone());

        Customers sCustomer= customerService.updateCustomer(customers);
        return new ResponseEntity<>(sCustomer,HttpStatus.OK);
    }
    @GetMapping("/{id}")
    public ResponseEntity<Customers> getCustomerById(@PathVariable Long id){
        Customers customers= customerService.getCustomerById(id);
        return new ResponseEntity<>(customers,HttpStatus.OK);
    }
    @GetMapping
    public ResponseEntity<List<Customers>> getAllCustomer(){
        List<Customers> customer= customerService.getAllCustomer();
        return new ResponseEntity<>(customer,HttpStatus.OK);
    }

    @GetMapping("/test")
    public String test() {
        System.out.println("=====> customerServices has been hit! <=====");
        return "CustomerService working";
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id){
        customerService.deleteCustomer(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

}
