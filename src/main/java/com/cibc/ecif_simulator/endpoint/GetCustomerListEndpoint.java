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
import com.cibc.ecif_simulator.service.CustomerService;

@Endpoint
public class GetCustomerListEndpoint {

    private static final Logger log
            = LoggerFactory.getLogger(
                    GetCustomerListEndpoint.class);
    private static final String NAMESPACE_URI
            = "http://emf.cibc.com/emb/bbd/";

    private final CustomerService service;

    public GetCustomerListEndpoint(
            CustomerService service) {

        this.service = service;
    }

    @PayloadRoot(
            namespace = NAMESPACE_URI,
            localPart = "GetCustomerList")
    @ResponsePayload
    public Source getCustomerList(
            @RequestPayload Source request) {

        String legalName
                = extractLegalName(request);
        log.info(
                "GetCustomerList request received. Search text={}",
                legalName);
        List<Customer> customers
                = service.searchCustomers(
                        legalName);
        log.info(
                "Search returned {} customer(s)",
                customers.size());
        String response
                = buildResponse(customers);

        return new StreamSource(
                new StringReader(response));
    }

    private String extractLegalName(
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

            String xml
                    = writer.toString();

            int start
                    = xml.indexOf("<LegalName>");

            int end
                    = xml.indexOf("</LegalName>");

            if (start != -1
                    && end != -1) {

                return xml.substring(
                        start + 11,
                        end).trim();
            }

        } catch (Exception e) {

            log.error(
                    "Failed to extract LegalName from request",
                    e);
        }

        return "";
    }

    private String buildResponse(
            List<Customer> customers) {
        if (customers.isEmpty()) {

            return """
        <GetCustomerListResponse>

            <ResponseHeader>

                <Status>

                    <StatusCode>
                        001
                    </StatusCode>

                    <StatusMessage>
                        No customers found
                    </StatusMessage>

                </Status>

            </ResponseHeader>

        </GetCustomerListResponse>
        """;
        }
        StringBuilder xml
                = new StringBuilder();

        xml.append("""
        <GetCustomerListResponse>

                <ResponseHeader>

                <Status>

                        <StatusCode>
                        001
                        </StatusCode>

                        <StatusMessage>
                        Transaction processed successfully
                        </StatusMessage>

                </Status>

                </ResponseHeader>

        """);

        for (Customer customer
                : customers) {

            xml.append("""
    <CustomerList ECIFID="%s"
                  IntegrityKey="SIM%s">

        <Organization>
            <OrganizationName>
                <LegalName>%s</LegalName>
            </OrganizationName>
        </Organization>
        <Address>
        <Street>%s</Street>
        <City>%s</City>
        <ProvinceState>%s</ProvinceState>
        <PostalCode>%s</PostalCode>
        </Address>
        </CustomerList>
""".formatted(
                    customer.getEcifId(),
                    customer.getEcifId(),
                    customer.getLegalName(),
                    customer.getStreetName(),
                    customer.getCity(),
                    customer.getProvince(),
                    customer.getPostalCode()));
        }

        xml.append("""
                </GetCustomerListResponse>
                """);

        return xml.toString();
    }
}
