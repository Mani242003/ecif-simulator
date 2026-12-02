package com.cibc.ecif_simulator.model;

import java.util.List;

public class CustomerStore {

    private List<Customer> customers;

    public List<Customer> getCustomers() {
        return customers;
    }

    public void setCustomers(
            List<Customer> customers) {
        this.customers = customers;
    }
}