package com.example.movieapplication.Model;

import java.util.LinkedList;
import java.util.List;

/**
 * Represents a customer in the movie application
 * 
 * @author Owen Huxter
 */
public class Customer extends AbstractUser {
    private static int totalCustomers = 0;
    private static final List<Customer> customerList = new LinkedList<>();

    /***
     * Constructor of Customer, just used to call a super constructor
     * 
     * @param pEmail the email of the customer
     * 
     * @param pFirstName the first name of the customer
     * 
     * @param pLastName the last name of the customer
     * 
     * @param pPassword the password of the customer
     * 
     */
    public Customer(String pEmail, String pFirstName, String pLastName, String pPassword) {
        super(pEmail, pFirstName, pLastName, pPassword);
    }

    /**
     * @param pEmail
     * @return boolean
     */
    public static boolean isEmailAlreadyRegistered(String pEmail) {
        for (Customer customer : customerList) {
            if (customer.getEmail().equalsIgnoreCase(pEmail)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns the list of all customers created during the one instance of the
     * application.
     * 
     * @return List<Customer>
     */
    public static List<Customer> getCustomerList() {
        return customerList;
    }

    /**
     * takes a newly constructed customer and adds it to the list of customers,
     * increments the total number of customers, and prints out a message
     * indicating that a new customer has been added.
     * 
     * @param customer
     */
    public static void addCustomer(Customer customer) {
        customerList.add(customer);
        totalCustomers++;
        System.out.println("Customer added. Total customers: " + totalCustomers);
    }
}