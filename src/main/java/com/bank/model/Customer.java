package com.bank.model;

public class Customer {

    private int customerId;
    private String name;
    private String email;
    private String phone;
    private String address;

    public Customer(String name, String email, String phone, String address) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.address = address;
    }

    public Customer(int customerId, String name, String email, String phone, String address) {
        this(name, email, phone, address);
        this.customerId = customerId;
    }

    public int getCustomerId() { return customerId; }

    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getName() { return name; }

    public String getEmail() { return email; }

    public String getPhone() { return phone; }

    public String getAddress() { return address; }

    @Override
    public String toString() {
        return "Customer [" + customerId + "] " + name + " | " + email + " | " + phone + " | " + address;
    }
}