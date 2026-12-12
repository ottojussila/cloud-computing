package fi.vamk.cloudcomputing.group3.client.model;

import java.util.List;

public record CustomerDetailResponse(
        Customer customer,
        List<Laptop> laptops,
        List<SupportAgreement> agreements,
        List<SupportTicket> tickets
) {}
