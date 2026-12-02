package com.cibc.ecif_simulator.model;

import java.util.List;

public class CrossReferenceStore {

    private List<CrossReference> crossReferences;

    public List<CrossReference> getCrossReferences() {
        return crossReferences;
    }

    public void setCrossReferences(
            List<CrossReference> crossReferences) {
        this.crossReferences = crossReferences;
    }
}