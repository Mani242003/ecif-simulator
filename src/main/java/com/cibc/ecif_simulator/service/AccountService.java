package com.cibc.ecif_simulator.service;

import java.util.List;

import com.cibc.ecif_simulator.model.Account;

public interface AccountService {

    List<Account> getAccountsByEcifId(
            String ecifId);

}