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

import com.cibc.ecif_simulator.model.CrossReference;
import com.cibc.ecif_simulator.service.CrossReferenceService;

@Endpoint
public class MaintainCrossReferencesEndpoint {

    private static final Logger log
            = LoggerFactory.getLogger(
                    MaintainCrossReferencesEndpoint.class);
    private static final String NAMESPACE_URI = "http://emf.cibc.com/emb/bbd/";

    private final CrossReferenceService service;

    public MaintainCrossReferencesEndpoint(
            CrossReferenceService service) {

        this.service = service;
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "MaintainCrossReferences")
    @ResponsePayload
    public Source maintainCrossReferences(
            @RequestPayload Source request) {

        String xml = convertToString(request);

        String ecifId = extractValue(
                xml,
                "ECIFID");

        String crossRefId = extractValue(
                xml,
                "ID");
        log.info(
                "MaintainCrossReferences request received. ECIFID={}, CrossRefId={}",
                ecifId,
                crossRefId);
        if (xml.contains("<Add")) {
            log.info(
                    "Adding CrossReference {} for ECIF {}",
                    crossRefId,
                    ecifId);

            CrossReference reference = new CrossReference();

            reference.setEcifId(ecifId);
            reference.setCrossRefId(crossRefId);
            reference.setSystem("GEMS");

            service.addCrossReference(
                    ecifId,
                    reference);

            return buildSuccessResponse(
                    "ADD SUCCESS",
                    crossRefId);
        }

        if (xml.contains("<Remove")) {
            log.info(
                    "Removing CrossReference {} for ECIF {}",
                    crossRefId,
                    ecifId);
            service.removeCrossReference(
                    ecifId,
                    crossRefId);

            return buildSuccessResponse(
                    "REMOVE SUCCESS",
                    crossRefId);
        }
        log.warn(
                "No Add or Remove action found for ECIF {}",
                ecifId);
        return buildSuccessResponse(
                "NO ACTION",
                crossRefId);
    }

    private String convertToString(
            Source request) {

        try {

            StringWriter writer = new StringWriter();

            Transformer transformer = TransformerFactory
                    .newInstance()
                    .newTransformer();

            transformer.transform(
                    request,
                    new StreamResult(writer));

            return writer.toString();

        } catch (Exception e) {

            log.error(
                    "Failed to convert MaintainCrossReferences request",
                    e);

            throw new RuntimeException(e);
        }
    }

    private String extractValue(
            String xml,
            String tag) {

        int start = xml.indexOf(
                "<" + tag + ">");

        int end = xml.indexOf(
                "</" + tag + ">");

        if (start == -1
                || end == -1) {

            return null;
        }

        return xml.substring(
                start + tag.length() + 2,
                end).trim();
    }

    private Source buildSuccessResponse(
            String statusMessage,
            String crossRefId) {

        String response
                = """
            <MaintainCrossReferencesResponse>

                <ResponseHeader>

                    <Status>

                        <StatusCode>
                            001
                        </StatusCode>

                        <StatusMessage>
                            %s
                        </StatusMessage>

                    </Status>

                </ResponseHeader>

                <CrossReferenceDetails>

                    <CrossReference>

                        <ID>
                            %s
                        </ID>

                    </CrossReference>

                </CrossReferenceDetails>

            </MaintainCrossReferencesResponse>
            """
                        .formatted(
                                statusMessage,
                                crossRefId);

        return new StreamSource(
                new StringReader(response));
    }
}
