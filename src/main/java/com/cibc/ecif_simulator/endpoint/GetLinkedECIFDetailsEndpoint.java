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
import com.cibc.ecif_simulator.model.Customer;
import com.cibc.ecif_simulator.service.AccountService;
import com.cibc.ecif_simulator.service.CustomerService;
import com.fasterxml.jackson.databind.ObjectMapper;

@Endpoint
public class GetLinkedECIFDetailsEndpoint {

    private static final Logger log
            = LoggerFactory.getLogger(
                    GetLinkedECIFDetailsEndpoint.class);
    private static final String NAMESPACE_URI = "http://emf.cibc.com/emb/bbd/";

    private final CustomerService customerService;
    private final AccountService accountService;

    public GetLinkedECIFDetailsEndpoint(
            CustomerService customerService,
            AccountService accountService) {

        this.customerService = customerService;
        this.accountService = accountService;

    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "GetLinkedECIFDetails")
    @ResponsePayload
    public Source getLinkedEcifDetails(
            @RequestPayload Source request) {

        String xml = convertToString(request);

        String companyId = extractValue(
                xml,
                "CompanyId");

        String ecifId = extractValue(
                xml,
                "ECIFID");
        String crossRefId = extractValue(
                xml,
                "CrossRefId");

        Customer customer = customerService
                .getCustomerByEcifId(
                        ecifId);
        log.info(
                "GetLinkedECIFDetails request received. CompanyId={}, ECIFID={}",
                companyId,
                ecifId);
        List<Account> accounts = accountService
                .getAccountsByEcifId(
                        ecifId);
        log.info(
                "Found {} account(s) for ECIFID={}",
                accounts.size(),
                ecifId);
        String relationshipRefId = findRelationshipRefId(
                companyId,
                ecifId);
        StringBuilder accountXml = new StringBuilder();
        if (accounts != null) {
            for (Account account : accounts) {

                accountXml.append(
                        String.format(
                                """
<Product>

    <ProductType>
        %s
    </ProductType>

    <BranchOfAccount>
        %s
    </BranchOfAccount>

    <ProductNumber>
        %s
    </ProductNumber>

</Product>
""",
                                account.getType(),
                                account.getTransit(),
                                account.getAccountNumber()));
            }
        }

        String response = String.format(
                """
                 <GetLinkedECIFDetailsResponse>

                <Customer>

                        <ECIFID>
                        %s
                        </ECIFID>

                        <LegalName>
                        %s
                        </LegalName>

                        <CrossReference>

                        <CrossRefId>
                                %s
                        </CrossRefId>

                        </CrossReference>

                </Customer>

                <Products>

                        %s

                </Products>

                </GetLinkedECIFDetailsResponse>
                """,
                ecifId,
                customer != null
                        ? customer.getLegalName()
                        : "",
                relationshipRefId,
                accountXml.toString());

        return new StreamSource(
                new StringReader(response));
    }

    private String findRelationshipRefId(
            String companyId,
            String ecifId) {

        try {

            ObjectMapper mapper = new ObjectMapper();

            CompanyLinkStore store = mapper.readValue(
                    new java.io.File(
                            "data/company-links.json"),
                    CompanyLinkStore.class);

            List<CompanyLink> links = store.getLinks();

            for (CompanyLink link : links) {

                if (link.getCompanyId()
                        .equals(companyId)
                        && link.getEcifId()
                                .equals(ecifId)) {

                    return link.getCrossRefId();
                }
            }

        } catch (Exception e) {

            log.error(
                    "Failed to find CrossRefId for CompanyId={} and ECIFID={}",
                    companyId,
                    ecifId,
                    e);
        }
        log.warn(
                "No CrossRefId found for CompanyId={} and ECIFID={}",
                companyId,
                ecifId);
        return "";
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

            throw new RuntimeException(e);
        }
    }

    private String extractValue(
            String xml,
            String tag) {

        int start = xml.indexOf("<" + tag + ">");

        int end = xml.indexOf("</" + tag + ">");

        if (start == -1
                || end == -1) {

            return null;
        }

        return xml.substring(
                start + tag.length() + 2,
                end).trim();
    }
}
