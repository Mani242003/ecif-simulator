package com.cibc.ecif_simulator.service;

import java.util.List;

public interface CompanyLinkService {

        List<String> getLinkedEcifs(
                        String companyId);

        void linkEcif(
                        String companyId,
                        String ecifId,
                        String crossRefId);
        void unlinkEcif(
        String companyId,
        String ecifId);

}