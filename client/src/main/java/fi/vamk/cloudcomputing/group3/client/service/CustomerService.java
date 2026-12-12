package fi.vamk.cloudcomputing.group3.client.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.client.RestClient;

import fi.vamk.cloudcomputing.group3.client.model.Customer;
import fi.vamk.cloudcomputing.group3.client.model.CustomerDetailResponse;

public class CustomerService {

    private final RestClient restClient;

    public CustomerService(RestClient restClient) {
        this.restClient = restClient;
    }

    public List<Customer> getAllCustomers() {
        return restClient.get()
                .uri("/api/customers")
                .retrieve()
                .body(new ParameterizedTypeReference<List<Customer>>() {});
    }

    public CustomerDetailResponse getCustomerDetail(String customerId) {
        return restClient.get()
                .uri("/api/customers/{customerId}", customerId)
                .retrieve()
                .body(CustomerDetailResponse.class);
    }

    public Path downloadAgreementPdf(String agreementId, Path destination) throws IOException {
        byte[] pdfBytes = restClient.get()
                .uri("/api/agreements/{agreementId}/pdf", agreementId)
                .retrieve()
                .body(byte[].class);

        if (pdfBytes == null || pdfBytes.length == 0) {
            throw new IOException("Received empty PDF file from server.");
        }

        Files.write(destination, pdfBytes);
        return destination;
    }
}
