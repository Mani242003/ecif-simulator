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

import com.cibc.ecif_simulator.model.Account;
import com.cibc.ecif_simulator.model.CompanyLink;
import com.cibc.ecif_simulator.model.CompanyLinkStore;
import com.cibc.ecif_simulator.service.AccountService;
import com.fasterxml.jackson.databind.ObjectMapper;

@Endpoint
public class GetNetWorthEndpoint {

    private static final Logger log
            = LoggerFactory.getLogger(
                    GetNetWorthEndpoint.class);
    private static final String NAMESPACE_URI = "http://emf.cibc.com/emb/bbd/";

    private final AccountService accountService;

    public GetNetWorthEndpoint(
            AccountService accountService) {

        this.accountService = accountService;
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "GetNetWorth")
    @ResponsePayload
    public Source getNetWorth(
            @RequestPayload Source request) {

        String ecifId = extractEcifId(request);
        log.info(
                "GetNetWorth request received for ECIFID={}",
                ecifId);
        List<Account> accounts = accountService.getAccountsByEcifId(
                ecifId);
        log.info(
                "Found {} account(s) for ECIFID={}",
                accounts.size(),
                ecifId);
        String response = buildResponse(
                ecifId,
                accounts);

        return new StreamSource(
                new StringReader(response));
    }

    private String extractEcifId(
            Source request) {

        try {

            StringWriter writer = new StringWriter();

            Transformer transformer = TransformerFactory
                    .newInstance()
                    .newTransformer();

            transformer.transform(
                    request,
                    new StreamResult(writer));

            String xml = writer.toString();

            int start = xml.indexOf("<ECIFID>");

            int end = xml.indexOf("</ECIFID>");

            if (start != -1
                    && end != -1) {

                return xml.substring(
                        start + 8,
                        end).trim();
            }

        } catch (Exception e) {

            log.error(
                    "Failed to extract ECIFID",
                    e);
        }

        return null;
    }

    // private String extractValue(
    //                 String xml,
    //                 String tag) {
    //         int start = xml.indexOf("<" + tag + ">");
    //         int end = xml.indexOf("</" + tag + ">");
    //         if (start == -1 || end == -1) {
    //                 return null;
    //         }
    //         return xml.substring(
    //                         start + tag.length() + 2,
    //                         end).trim();
    // }
    private String buildResponse(
            String ecifId,
            List<Account> accounts) {
        String crossRefId = findCrossRefId(
                ecifId);
        StringBuilder xml = new StringBuilder();

        xml.append("""
                                <GetNetWorthResponse>

                                    <ResponseHeader>

                                        <StatusCode>001</StatusCode>

                                        <StatusMessage>
                                            Success
                                        </StatusMessage>

                                    </ResponseHeader>

                                    <Party>
                                """);

        for (Account account : accounts) {

            xml.append(
                    String.format("""
                                                            <Product>

                                                                <ECIFID>%s</ECIFID>

                                                                <CrossRefIds>

                                                                    <CrossRefId>
                                                                        %s
                                                                    </CrossRefId>

                                                                </CrossRefIds>

                                                                <AccountNumber>%s</AccountNumber>

                                                                <Transit>%s</Transit>

                                                                <ProductType>%s</ProductType>

                                                            </Product>
                                                        """,
                            ecifId,
                            crossRefId,
                            account.getAccountNumber(),
                            account.getTransit(),
                            account.getType()));

        }

        xml.append("""
                                    </Party>

                                </GetNetWorthResponse>
                                """);

        return xml.toString();
    }

    private String findCrossRefId(
            String ecifId) {

        try {

            ObjectMapper mapper = new ObjectMapper();

            CompanyLinkStore store = mapper.readValue(
                    new java.io.File(
                            "data/company-links.json"),
                    CompanyLinkStore.class);

            for (CompanyLink link : store.getLinks()) {

                if (link.getEcifId()
                        .equals(ecifId)) {

                    return link.getCrossRefId();
                }
            }

        } catch (Exception e) {

            log.error(
                    "Failed to find CrossRefId for ECIFID={}",
                    ecifId,
                    e);
        }
        log.warn(
                "No CrossRefId found for ECIFID={}",
                ecifId);

        return "";
    }

}
