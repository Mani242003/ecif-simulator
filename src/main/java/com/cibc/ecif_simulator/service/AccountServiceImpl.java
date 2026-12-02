package com.cibc.ecif_simulator.service;

import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Service;

import com.cibc.ecif_simulator.cache.SimulatorCache;
import com.cibc.ecif_simulator.model.Account;

@Service
public class AccountServiceImpl
        implements AccountService {

    private final SimulatorCache cache;

    public AccountServiceImpl(
            SimulatorCache cache) {

        this.cache = cache;
    }

    @Override
    public List<Account> getAccountsByEcifId(
            String ecifId) {

        return cache.getAccountMap()
                .getOrDefault(
                        ecifId,
                        Collections.emptyList());
    }
}