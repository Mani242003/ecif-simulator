package com.cibc.ecif_simulator.endpoint;

import java.io.StringReader;
import java.io.StringWriter;

import javax.xml.transform.Source;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.stream.StreamSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

import com.cibc.ecif_simulator.model.Customer;
import com.cibc.ecif_simulator.service.CustomerService;

@Endpoint
public class GetCustomerEndpoint {

    private static final Logger log
            = LoggerFactory.getLogger(
                    GetCustomerEndpoint.class);
    private static final String NAMESPACE_URI = "http://emf.cibc.com/emb/bbd/";

    private final CustomerService service;

    public GetCustomerEndpoint(
            CustomerService service) {

        this.service = service;
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "GetCustomer")
    @ResponsePayload
    public Source getCustomer(
            @RequestPayload Source request) {

        String ecifId = extractEcifId(request);

        log.info(
                "GetCustomer request received for ECIFID={}",
                ecifId);

        Customer customer = service.getCustomerByEcifId(
                ecifId);
 if (customer == null) {

    log.warn(
            "Customer not found for ECIFID={}",
            ecifId);

    String response =
            """
            <GetCustomerResponse>

                <ResponseHeader>

                    <StatusCode>
                        404
                    </StatusCode>

                    <StatusMessage>
                        Customer Not Found
                    </StatusMessage>

                </ResponseHeader>

            </GetCustomerResponse>
            """;

    return new StreamSource(
            new StringReader(response));
}
        String response = buildResponse(customer);

        return new StreamSource(
                new StringReader(response));
    }

    private String buildResponse(
            Customer customer) {

        return """
                <GetCustomerResponse>

                    <ResponseHeader>

                        <StatusCode>
                            001
                        </StatusCode>

                        <StatusMessage>
                            Success
                        </StatusMessage>

                    </ResponseHeader>

                    <CustomerDetails>

                        <Customer>

                            <ECIFID>
                                %s
                            </ECIFID>

                            <LegalName>
                                %s
                            </LegalName>

                            <StreetName>
                                %s
                            </StreetName>

                            <City>
                                %s
                            </City>

                            <PostalCode>
                                %s
                            </PostalCode>

                            <Province>
                                %s
                            </Province>
                            <Approved>
                                %s
                            </Approved>

                        </Customer>

                    </CustomerDetails>

                </GetCustomerResponse>
                """
                .formatted(
                        customer.getEcifId(),
                        customer.getLegalName(),
                        customer.getStreetName(),
                        customer.getCity(),
                        customer.getPostalCode(),
                        customer.getProvince(),
                        customer.isApproved());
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
                    new javax.xml.transform.stream.StreamResult(
                            writer));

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
                    "Failed to extract ECIFID from request",
                    e);
        }

        return null;
    }

}
