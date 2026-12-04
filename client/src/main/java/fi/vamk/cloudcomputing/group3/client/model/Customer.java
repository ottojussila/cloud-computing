package fi.vamk.cloudcomputing.group3.client.model;

public record Customer(
        String customerId,
        String organisationName,
        String supportEmail,
        String site
) {}