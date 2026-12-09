package fi.vamk.cloudcomputing.group3.client.service;

import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import fi.vamk.cloudcomputing.group3.client.model.LaptopDetailResponse;

public class LaptopService {

    private final RestClient restClient;

    public LaptopService(RestClient restClient) {
        this.restClient = restClient;
    }

    public LaptopDetailResponse findLaptop(String deviceId) {

        return restClient.get()
                .uri("/api/laptops/{deviceId}", deviceId)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(LaptopDetailResponse.class);
    }
}