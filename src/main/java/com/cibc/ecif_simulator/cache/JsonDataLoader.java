package com.cibc.ecif_simulator.cache;

import java.io.File;
import java.util.ArrayList;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.cibc.ecif_simulator.model.Account;
import com.cibc.ecif_simulator.model.AccountStore;
import com.cibc.ecif_simulator.model.CompanyLink;
import com.cibc.ecif_simulator.model.CompanyLinkStore;
import com.cibc.ecif_simulator.model.Customer;
import com.cibc.ecif_simulator.model.CustomerStore;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class JsonDataLoader
        implements CommandLineRunner {

    private static final Logger log
            = LoggerFactory.getLogger(
                    JsonDataLoader.class);
    private final SimulatorCache cache;

    public JsonDataLoader(
            SimulatorCache cache) {

        this.cache = cache;
    }

    @Override
    public void run(String... args)
            throws Exception {

        loadCustomers();

        loadAccounts();
        // loadCrossReferences();
        loadCompanyLinks();

        log.info(
                "Simulator cache loaded successfully");
    }

    private void loadCustomers()
            throws Exception {

        ObjectMapper mapper = new ObjectMapper();

        CustomerStore store = mapper.readValue(
                new File(
                        "data/customers.json"),
                CustomerStore.class);

        for (Customer customer : store.getCustomers()) {

            cache.getCustomerMap()
                    .put(
                            customer.getEcifId(),
                            customer);
        }

        log.info(
                "Customers loaded: {}",
                cache.getCustomerMap().size());
    }

    private void loadAccounts()
            throws Exception {

        ObjectMapper mapper = new ObjectMapper();

        AccountStore store = mapper.readValue(
                new File(
                        "data/accounts.json"),
                AccountStore.class);

        for (Account account : store.getAccounts()) {

            cache.getAccountMap()
                    .computeIfAbsent(
                            account.getEcifId(),
                            key -> new ArrayList<>())
                    .add(account);
        }

        log.info(
                "Account groups loaded: {}",
                cache.getAccountMap().size());
    }

    private void loadCompanyLinks()
            throws Exception {

        ObjectMapper mapper = new ObjectMapper();

        File file = new File(
                "data/company-links.json");

        if (!file.exists()) {
            return;
        }

        CompanyLinkStore store = mapper.readValue(
                file,
                CompanyLinkStore.class);

        for (CompanyLink link : store.getLinks()) {

            cache.getCompanyLinks()
                    .add(link);

            cache.getCompanyLinkMap()
                    .computeIfAbsent(
                            link.getCompanyId(),
                            key -> new ArrayList<>())
                    .add(link.getEcifId());
        }

        log.info(
                "Company links loaded: {}",
                store.getLinks().size());
    }

    // private void loadCrossReferences()
    //                 throws Exception {
    //         ObjectMapper mapper = new ObjectMapper();
    //         CrossReferenceStore store = mapper.readValue(
    //                         new File(
    //                                         "data/cross-references.json"),
    //                         CrossReferenceStore.class);
    //         for (CrossReference reference : store.getCrossReferences()) {
    //                 cache.getCrossReferenceMap()
    //                                 .computeIfAbsent(
    //                                                 reference.getEcifId(),
    //                                                 k -> new ArrayList<>())
    //                                 .add(reference);
    //         }
    //         System.out.println(
    //                         "CROSS REFERENCES LOADED : "
    //                                         + store.getCrossReferences()
    //                                                         .size());
    // }
}
