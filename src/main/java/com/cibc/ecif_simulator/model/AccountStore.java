package com.cibc.ecif_simulator.model;

import java.util.List;

public class AccountStore {

    private List<Account> accounts;

    public List<Account> getAccounts() {
        return accounts;
    }

    public void setAccounts(
            List<Account> accounts) {
        this.accounts = accounts;
    }
}