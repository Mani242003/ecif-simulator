package com.cibc.ecif_simulator.service;

import java.util.List;

import com.cibc.ecif_simulator.model.Customer;

public interface CustomerService {
    List<Customer> searchCustomers(
        String legalName);
    Customer getCustomerByEcifId(
            String ecifId);
    

}
