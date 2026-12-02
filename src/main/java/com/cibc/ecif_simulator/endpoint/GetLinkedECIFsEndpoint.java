package com.cibc.ecif_simulator.endpoint;

import java.io.StringReader;
import java.io.StringWriter;
import java.util.List;

import javax.xml.transform.Source;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

import com.cibc.ecif_simulator.model.Customer;
import com.cibc.ecif_simulator.service.CompanyLinkService;
import com.cibc.ecif_simulator.service.CustomerService;

@Endpoint
public class GetLinkedECIFsEndpoint {

    private static final Logger log
            = LoggerFactory.getLogger(
                    GetLinkedECIFsEndpoint.class);
    private static final String NAMESPACE_URI
            = "http://emf.cibc.com/emb/bbd/";
    private final CustomerService customerService;
    private final CompanyLinkService service;

    public GetLinkedECIFsEndpoint(
            CompanyLinkService service,
            CustomerService customerService) {

        this.service = service;
        this.customerService = customerService;
    }

    @PayloadRoot(
            namespace = NAMESPACE_URI,
            localPart = "GetLinkedECIFs")
    @ResponsePayload
    public Source getLinkedEcifs(
            @RequestPayload Source request) {

        String xml
                = convertToString(request);

        String companyId
                = extractValue(
                        xml,
                        "CompanyId");
        log.info(
                "GetLinkedECIFs request received for CompanyId={}",
                companyId);
        List<String> ecifs
                = service.getLinkedEcifs(
                        companyId);
        log.info(
                "Found {} linked ECIF(s) for CompanyId={}",
                ecifs.size(),
                companyId);
        StringBuilder response
                = new StringBuilder();

        response.append("""
                <GetLinkedECIFsResponse>
                """);

        for (String ecif : ecifs) {

            Customer customer
                    = customerService
                            .getCustomerByEcifId(
                                    ecif);

            response.append(
                    String.format(
                            """
                    <LinkedECIF>

                        <ECIFID>
                            %s
                        </ECIFID>

                        <LegalName>
                            %s
                        </LegalName>

                    </LinkedECIF>
                    """,
                            ecif,
                            customer.getLegalName()));
        }
        response.append("""
                </GetLinkedECIFsResponse>
                """);

        return new StreamSource(
                new StringReader(
                        response.toString()));
    }

    private String convertToString(
            Source request) {

        try {

            StringWriter writer
                    = new StringWriter();

            Transformer transformer
                    = TransformerFactory
                            .newInstance()
                            .newTransformer();

            transformer.transform(
                    request,
                    new StreamResult(writer));

            return writer.toString();

        } catch (Exception e) {

            log.error(
                    "Failed to convert SOAP request",
                    e);

            throw new RuntimeException(e);
        }
    }

    private String extractValue(
            String xml,
            String tag) {

        int start
                = xml.indexOf("<" + tag + ">");

        int end
                = xml.indexOf("</" + tag + ">");

        if (start == -1
                || end == -1) {

            return null;
        }

        return xml.substring(
                start + tag.length() + 2,
                end).trim();
    }
}
