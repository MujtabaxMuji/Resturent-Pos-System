package com.microservices.customerservice.dto;

public class CustomerEvent {

    private Long customerId;
    private String name;
    private String email;
    private String phone;
    private String action;

    public CustomerEvent() {}

    public CustomerEvent(Long customerId, String name, String email, String phone, String action) {
        this.customerId = customerId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.action = action;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    @Override
    public String toString() {
        return "CustomerEvent{" +
                "customerId=" + customerId +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", action='" + action + '\'' +
                '}';
    }
}