package com.cibc.ecif_simulator.generator;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.cibc.ecif_simulator.config.SimulatorConfig;
import com.cibc.ecif_simulator.model.Account;
import com.cibc.ecif_simulator.model.AccountStore;
import com.cibc.ecif_simulator.model.CrossReference;
import com.cibc.ecif_simulator.model.CrossReferenceStore;
import com.cibc.ecif_simulator.model.Customer;
import com.cibc.ecif_simulator.model.CustomerStore;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class SimulatorDataGenerator
        implements CommandLineRunner {

    private final SimulatorConfig config;
private static final Logger log =
        LoggerFactory.getLogger(
                SimulatorDataGenerator.class);
    public SimulatorDataGenerator(
            SimulatorConfig config) {

        this.config = config;
    }

    @Override
    public void run(String... args)
            throws Exception {

        generateData();
    }

    private void generateData()
            throws Exception {

        File customerFile =
        new File(
                "data/customers.json");

        if (config.isForceRegenerate()) {

log.info(
        "Force regeneration enabled");

        deleteExistingFiles();
        }

        if (customerFile.exists()
                && !config.isForceRegenerate()) {

  log.info(
        "Simulator data already exists");

        return;
        }

        if (customerFile.exists()
                && !config.isForceRegenerate()) {

     log.info(
        "Simulator data already exists");

        return;
        }
        ObjectMapper mapper =
                new ObjectMapper();
log.info(
        "Generating simulator data for {} ECIFs",
        config.getEcifCount());
        List<Customer> customers =
                new ArrayList<>();

        List<Account> accounts =
                new ArrayList<>();

        List<CrossReference> crossReferences =
                new ArrayList<>();

        Random random =
                new Random();

        for (int i = 1;
             i <= config.getEcifCount();
             i++) {

            String ecifId =
                    String.valueOf(
                            1000000000L + i);

            Customer customer =
                    new Customer();

            customer.setEcifId(ecifId);
            customer.setLegalName(
                    "COMPANY_" + i);

            customer.setApproved(
                    false);

            customer.setStreetName(
                    i + " TEST STREET");

            customer.setCity(
                    "TORONTO");

            customer.setPostalCode(
                    "P0X1C0");

            customer.setProvince(
                    "ON");

            customers.add(customer);

            generateAccounts(
                    accounts,
                    random,
                    ecifId,
                    "DEP",
                    config.getDepMin(),
                    config.getDepMax());

            generateAccounts(
                    accounts,
                    random,
                    ecifId,
                    "LOAN",
                    config.getLoanMin(),
                    config.getLoanMax());

            generateAccounts(
                    accounts,
                    random,
                    ecifId,
                    "CREDIT",
                    config.getCreditMin(),
                    config.getCreditMax());

            generateAccounts(
                    accounts,
                    random,
                    ecifId,
                    "GLOBAL",
                    config.getGlobalMin(),
                    config.getGlobalMax());

       
        }

        CustomerStore customerStore =
                new CustomerStore();

        customerStore.setCustomers(
                customers);

        AccountStore accountStore =
                new AccountStore();

        accountStore.setAccounts(
                accounts);

        CrossReferenceStore
                crossReferenceStore =
                new CrossReferenceStore();

        crossReferenceStore
                .setCrossReferences(
                        crossReferences);

        new File("data").mkdirs();

        mapper.writerWithDefaultPrettyPrinter()
                .writeValue(
                        new File(
                                "data/customers.json"),
                        customerStore);

        mapper.writerWithDefaultPrettyPrinter()
                .writeValue(
                        new File(
                                "data/accounts.json"),
                        accountStore);

        mapper.writerWithDefaultPrettyPrinter()
                .writeValue(
                        new File(
                                "data/cross-references.json"),
                        crossReferenceStore);

        log.info(
        "Simulator data generated successfully");
    }

 

    private void generateAccounts(
            List<Account> accounts,
            Random random,
            String ecifId,
            String accountType,
            int min,
            int max) {

        int count =
                random.nextInt(
                        max - min + 1)
                        + min;

        for (int i = 1;
            i <= count;
            i++) {

            Account account =
                    new Account();

            account.setEcifId(ecifId);

            account.setTransit(
                    String.format(
                            "%05d",
                            random.nextInt(99999)));

            account.setAccountNumber(
                    String.format(
                            "%07d",
                            random.nextInt(9999999)));

           account.setType(accountType);
           account.setApproved(false);

            accounts.add(account);
        }
            }
        private void deleteExistingFiles() {
log.info(
        "Deleting existing simulator data files");
    new File(
            "data/customers.json")
            .delete();

    new File(
            "data/accounts.json")
            .delete();

    new File(
            "data/cross-references.json")
            .delete();
}
        
}