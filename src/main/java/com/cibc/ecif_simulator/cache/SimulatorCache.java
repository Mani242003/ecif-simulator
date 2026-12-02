package com.cibc.ecif_simulator.cache;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.cibc.ecif_simulator.model.Account;
import com.cibc.ecif_simulator.model.CompanyLink;
import com.cibc.ecif_simulator.model.CrossReference;
import com.cibc.ecif_simulator.model.Customer;

@Component
public class SimulatorCache {

    private final Map<String, Customer> customerMap
            = new HashMap<>();

    private final Map<String, List<Account>> accountMap
            = new HashMap<>();
    private final Map<String, List<CrossReference>> crossReferenceMap
            = new HashMap<>();
    private final List<CompanyLink> companyLinks
            = new ArrayList<>();
    private final Map<String, List<String>> companyLinkMap
            = new HashMap<>();

    public Map<String, List<CrossReference>>
            getCrossReferenceMap() {

        return crossReferenceMap;
    }

    public Map<String, List<String>>
            getCompanyLinkMap() {

        return companyLinkMap;
    }

    public List<CompanyLink>
            getCompanyLinks() {

        return companyLinks;
    }

    public Map<String, Customer> getCustomerMap() {
        return customerMap;
    }

    public Map<String, List<Account>> getAccountMap() {
        return accountMap;
    }
}
