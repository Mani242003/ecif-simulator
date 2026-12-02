package com.cibc.ecif_simulator.model;

public class CrossReference {

    private String crossRefId;

    private String ecifId;

    private String system;

    public String getCrossRefId() {
        return crossRefId;
    }

    public void setCrossRefId(String crossRefId) {
        this.crossRefId = crossRefId;
    }

    public String getEcifId() {
        return ecifId;
    }

    public void setEcifId(String ecifId) {
        this.ecifId = ecifId;
    }

    public String getSystem() {
        return system;
    }

    public void setSystem(String system) {
        this.system = system;
    }
}