package com.cibc.ecif_simulator.model;

public class Account {

    private String ecifId;

    private String transit;

    private String accountNumber;
    private boolean approved;
    private String type;

    public String getEcifId() {
        return ecifId;
    }

    public void setEcifId(String ecifId) {
        this.ecifId = ecifId;
    }

    public boolean isApproved() {
    return approved;
    }

    public void setApproved(boolean approved) {
        this.approved = approved;
    }
    public String getTransit() {
        return transit;
    }

    public void setTransit(String transit) {
        this.transit = transit;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}