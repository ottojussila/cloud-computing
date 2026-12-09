package fi.vamk.cloudcomputing.group3.client.model;

import java.time.LocalDate;

public record SupportAgreement (
    String agreementId,
    String customerId,
    String title,
    String supportPlan,
    LocalDate validFrom,
    LocalDate validUntil,
    String pdfPath
) {}

