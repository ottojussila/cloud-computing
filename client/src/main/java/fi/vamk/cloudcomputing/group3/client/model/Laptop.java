package fi.vamk.cloudcomputing.group3.client.model;

public record Laptop(
        String deviceId,
        String customerId,
        String manufacturer,
        String model,
        String serialNumber,
        String operatingSystem,
        String site,
        String status
) {}