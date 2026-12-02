package com.cibc.ecif_simulator.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SimulatorConfig {

    @Value("${simulator.ecif.count}")
    private int ecifCount;

    @Value("${simulator.dep.min}")
    private int depMin;

    @Value("${simulator.dep.max}")
    private int depMax;

    @Value("${simulator.loan.min}")
    private int loanMin;

    @Value("${simulator.loan.max}")
    private int loanMax;

    @Value("${simulator.credit.min}")
    private int creditMin;

    @Value("${simulator.credit.max}")
    private int creditMax;

    @Value("${simulator.global.min}")
    private int globalMin;

    @Value("${simulator.global.max}")
    private int globalMax;
    
    @Value("${simulator.force.regenerate}")
    private boolean forceRegenerate;

    public boolean isForceRegenerate() {
    return forceRegenerate;
}

    public int getEcifCount() {
        return ecifCount;
    }

    public int getDepMin() {
        return depMin;
    }

    public int getDepMax() {
        return depMax;
    }

    public int getLoanMin() {
        return loanMin;
    }

    public int getLoanMax() {
        return loanMax;
    }

    public int getCreditMin() {
        return creditMin;
    }

    public int getCreditMax() {
        return creditMax;
    }

    public int getGlobalMin() {
        return globalMin;
    }

    public int getGlobalMax() {
        return globalMax;
    }
}