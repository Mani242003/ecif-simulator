package com.cibc.ecif_simulator.model;

public class CompanyLink {

    private String companyId;

    private String ecifId;
    private String crossRefId;

    public String getCompanyId() {
        return companyId;
    }

    public void setCompanyId(String companyId) {
        this.companyId = companyId;
    }

    public String getEcifId() {
        return ecifId;
    }

    public void setEcifId(String ecifId) {
        this.ecifId = ecifId;
    }

    public void setCrossRefId(
            String crossRefId) {

        this.crossRefId = crossRefId;
    }

    public String getCrossRefId() {
        return crossRefId;
    }
}