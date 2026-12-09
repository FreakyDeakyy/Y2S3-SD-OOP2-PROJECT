package com.example.movieapplication.Model;

import java.util.LinkedList;
import java.util.List;

public class CustomerRepository {
    private int totalCustomers = 0;
    private final List<Customer> customerList = new LinkedList<>();

    public boolean isEmailAlreadyRegistered(String pEmail) {
        for (Customer customer : customerList) {
            if (customer.getEmail().equalsIgnoreCase(pEmail)) {
                return true;
            }
        }
        return false;
    }

    public List<Customer> getCustomerList() {
        return customerList;
    }

    public void addCustomer(Customer customer) {
        customerList.add(customer);
        totalCustomers++;
        System.out.println("Customer added. Total customers: " + totalCustomers);
    }
}
