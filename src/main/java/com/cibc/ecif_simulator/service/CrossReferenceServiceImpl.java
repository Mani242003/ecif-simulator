package com.cibc.ecif_simulator.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Service;

import com.cibc.ecif_simulator.cache.SimulatorCache;
import com.cibc.ecif_simulator.model.CrossReference;

@Service
public class CrossReferenceServiceImpl
                implements CrossReferenceService {

        private final SimulatorCache cache;
        private final CrossReferencePersistenceService persistenceService;

        public CrossReferenceServiceImpl(
                        SimulatorCache cache,
                        CrossReferencePersistenceService persistenceService) {

                this.cache = cache;
                this.persistenceService = persistenceService;
        }

        @Override
        public List<CrossReference> getCrossReferences(
                        String ecifId) {

                return cache.getCrossReferenceMap()
                                .getOrDefault(
                                                ecifId,
                                                Collections.emptyList());
        }

        @Override
        public void addCrossReference(
                        String ecifId,
                        CrossReference crossReference) {

                List<CrossReference> references = cache.getCrossReferenceMap()
                                .computeIfAbsent(
                                                ecifId,
                                                key -> new ArrayList<>());

                boolean exists = references.stream()
                                .anyMatch(
                                                reference -> crossReference.getCrossRefId()
                                                                .equals(
                                                                                reference.getCrossRefId()));

                if (!exists) {

                        references.add(
                                        crossReference);
                }

                persistenceService.saveCrossReferences();
        }

        @Override
        public void removeCrossReference(
                        String ecifId,
                        String crossRefId) {

                List<CrossReference> references = cache.getCrossReferenceMap()
                                .get(ecifId);

                if (references == null) {
                        return;
                }

                references.removeIf(
                                reference -> crossRefId.equals(
                                                reference.getCrossRefId()));

                persistenceService.saveCrossReferences();
        }

}