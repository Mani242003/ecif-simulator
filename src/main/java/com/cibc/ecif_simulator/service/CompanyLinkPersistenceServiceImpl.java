package com.cibc.ecif_simulator.service;

import java.io.File;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.cibc.ecif_simulator.cache.SimulatorCache;
import com.cibc.ecif_simulator.model.CompanyLink;
import com.cibc.ecif_simulator.model.CompanyLinkStore;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class CompanyLinkPersistenceServiceImpl
        implements CompanyLinkPersistenceService {

    private static final Logger log = LoggerFactory.getLogger(CompanyLinkServiceImpl.class);
    private final SimulatorCache cache;

    public CompanyLinkPersistenceServiceImpl(
            SimulatorCache cache) {

        this.cache = cache;
    }

    @Override
    public void saveCompanyLinks() {

        try {

            List<CompanyLink> links
                    = cache.getCompanyLinks();

            CompanyLinkStore store
                    = new CompanyLinkStore();

            store.setLinks(links);

            ObjectMapper mapper
                    = new ObjectMapper();

            mapper.writerWithDefaultPrettyPrinter()
                    .writeValue(
                            new File(
                                    "data/company-links.json"),
                            store);

            log.info(
                    "Company links persisted successfully");

        } catch (Exception e) {

            log.error(
                    "Failed to save company links",
                    e);

            throw new RuntimeException(e);
        }
    }
}
