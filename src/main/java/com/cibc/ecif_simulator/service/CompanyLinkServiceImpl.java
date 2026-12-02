package com.cibc.ecif_simulator.service;

import java.util.Collections;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.cibc.ecif_simulator.cache.SimulatorCache;
import com.cibc.ecif_simulator.model.CompanyLink;

@Service
public class CompanyLinkServiceImpl
        implements CompanyLinkService {

    private final SimulatorCache cache;
    private final CompanyLinkPersistenceService persistenceService;
    private static final Logger log
            = LoggerFactory.getLogger(
                    CompanyLinkServiceImpl.class);

    public CompanyLinkServiceImpl(
            SimulatorCache cache,
            CompanyLinkPersistenceService persistenceService) {

        this.cache = cache;
        this.persistenceService = persistenceService;
    }

    @Override
    public List<String> getLinkedEcifs(
            String companyId) {

        log.info(
                "Current CompanyLinkMap={}",
                cache.getCompanyLinkMap());

        return cache.getCompanyLinkMap()
                .getOrDefault(
                        companyId,
                        Collections.emptyList());
    }

    @Override
    public void linkEcif(
            String companyId,
            String ecifId,
            String crossRefId) {

        boolean exists
                = cache.getCompanyLinks()
                        .stream()
                        .anyMatch(
                                link
                                -> link.getCompanyId()
                                        .equals(companyId)
                                && link.getEcifId()
                                        .equals(ecifId));

        if (!exists) {
            log.info(
                    "Linking ECIF {} to Company {} with CrossRef {}",
                    ecifId,
                    companyId,
                    crossRefId);
            CompanyLink link
                    = new CompanyLink();

            link.setCompanyId(
                    companyId);

            link.setEcifId(
                    ecifId);

            link.setCrossRefId(
                    crossRefId);

            cache.getCompanyLinks()
                    .add(link);

            cache.getCompanyLinkMap()
                    .computeIfAbsent(
                            companyId,
                            key -> new java.util.ArrayList<>())
                    .add(ecifId);

            persistenceService
                    .saveCompanyLinks();
        } else {

            log.warn(
                    "ECIF {} already linked to Company {}",
                    ecifId,
                    companyId);
        }

    }

    @Override
    public void unlinkEcif(
            String companyId,
            String ecifId) {

        log.info(
                "Deleting ECIF {} from Company {}",
                ecifId,
                companyId);

        // cache.getCompanyLinks()
        //         .forEach(link
        //                 -> System.out.println(
        //                 link.getCompanyId()
        //                 + " | "
        //                 + link.getEcifId()));
        cache.getCompanyLinks()
                .removeIf(
                        link
                        -> link.getCompanyId()
                                .equals(companyId)
                        && link.getEcifId()
                                .equals(ecifId));

        // cache.getCompanyLinks()
        //         .forEach(link
        //                 -> System.out.println(
        //                 link.getCompanyId()
        //                 + " | "
        //                 + link.getEcifId()));
        persistenceService
                .saveCompanyLinks();
    }
}
