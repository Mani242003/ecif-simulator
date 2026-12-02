package com.cibc.ecif_simulator.endpoint;

import java.io.StringReader;
import java.io.StringWriter;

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

import com.cibc.ecif_simulator.service.CompanyLinkService;

@Endpoint
public class LinkECIFEndpoint {

    private static final Logger log
            = LoggerFactory.getLogger(
                    LinkECIFEndpoint.class);
    private static final String NAMESPACE_URI
            = "http://emf.cibc.com/emb/bbd/";

    private final CompanyLinkService service;

    public LinkECIFEndpoint(
            CompanyLinkService service) {

        this.service = service;
    }

    @PayloadRoot(
            namespace = NAMESPACE_URI,
            localPart = "LinkECIF")
    @ResponsePayload
    public Source linkEcif(@RequestPayload Source request) {

        String xml
                = convertToString(request);

        String companyId
                = extractValue(
                        xml,
                        "CompanyId");

        String ecifId
                = extractValue(
                        xml,
                        "ECIFID");
        String crossRefId
                = extractValue(
                        xml,
                        "CrossRefId");
        log.info(
                "Received LinkECIF request. CompanyId={}, ECIFID={}, CrossRefId={}",
                companyId,
                ecifId,
                crossRefId);
        service.linkEcif(
                companyId,
                ecifId,
                crossRefId
        );
        log.info(
                "LinkECIF completed successfully for CompanyId={} and ECIFID={}",
                companyId,
                ecifId);
        String response
                = """
                <LinkECIFResponse>

                    <StatusCode>
                        001
                    </StatusCode>

                    <StatusMessage>
                        LINK SUCCESS
                    </StatusMessage>

                </LinkECIFResponse>
                """;

        return new StreamSource(
                new StringReader(response));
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
