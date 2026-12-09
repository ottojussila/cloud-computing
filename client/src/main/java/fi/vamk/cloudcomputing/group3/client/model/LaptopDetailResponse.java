package fi.vamk.cloudcomputing.group3.client.model;

import java.util.List;

public record LaptopDetailResponse(
        Laptop laptop,
        Customer customer,
        List<SupportTicket> tickets
) {}