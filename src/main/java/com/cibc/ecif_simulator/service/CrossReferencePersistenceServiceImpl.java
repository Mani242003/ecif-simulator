package com.cibc.ecif_simulator.service;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.cibc.ecif_simulator.cache.SimulatorCache;
import com.cibc.ecif_simulator.model.CrossReference;
import com.cibc.ecif_simulator.model.CrossReferenceStore;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class CrossReferencePersistenceServiceImpl
        implements CrossReferencePersistenceService {

    private static final Logger log
            = LoggerFactory.getLogger(
                    CrossReferencePersistenceServiceImpl.class);
    private final SimulatorCache cache;

    public CrossReferencePersistenceServiceImpl(
            SimulatorCache cache) {

        this.cache = cache;
    }

    @Override
    public void saveCrossReferences() {

        try {

            List<CrossReference> allReferences
                    = new ArrayList<>();

            cache.getCrossReferenceMap()
                    .values()
                    .forEach(
                            allReferences::addAll);

            CrossReferenceStore store
                    = new CrossReferenceStore();

            store.setCrossReferences(
                    allReferences);

            ObjectMapper mapper
                    = new ObjectMapper();

            mapper.writerWithDefaultPrettyPrinter()
                    .writeValue(
                            new File(
                                    "data/cross-references.json"),
                            store);

            log.info(
                    "Cross references persisted successfully");

        } catch (Exception e) {

            log.error(
                    "Failed to save cross references",
                    e);

            throw new RuntimeException(e);
        }

    }
}
