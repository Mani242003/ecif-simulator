package com.cibc.ecif_simulator.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.cibc.ecif_simulator.cache.SimulatorCache;
import com.cibc.ecif_simulator.model.Customer;

@Service
public class CustomerServiceImpl
        implements CustomerService {

    private final SimulatorCache cache;

    public CustomerServiceImpl(
            SimulatorCache cache) {

        this.cache = cache;
    }

    @Override
    public Customer getCustomerByEcifId(
            String ecifId) {

        return cache
                .getCustomerMap()
                .get(ecifId);
    }

    @Override
    public List<Customer> searchCustomers(
            String legalName) {

        return cache.getCustomerMap()
                .values()
                .stream()
                .filter(customer ->
                        customer.getLegalName()
                                .toUpperCase()
                                .contains(
                                        legalName.toUpperCase()))
                .toList();
    }
}