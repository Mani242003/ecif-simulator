package com.cibc.ecif_simulator.service;

import java.util.List;

import com.cibc.ecif_simulator.model.CrossReference;

public interface CrossReferenceService {

    List<CrossReference> getCrossReferences(
            String ecifId);

    void addCrossReference(
            String ecifId,
            CrossReference crossReference);

    void removeCrossReference(
            String ecifId,
            String crossRefId);
}