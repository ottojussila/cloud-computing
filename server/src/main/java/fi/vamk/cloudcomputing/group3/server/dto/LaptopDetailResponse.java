package fi.vamk.cloudcomputing.group3.server.dto;

import fi.vamk.cloudcomputing.group3.server.entity.Customer;
import fi.vamk.cloudcomputing.group3.server.entity.Laptop;
import fi.vamk.cloudcomputing.group3.server.entity.SupportTicket;
import java.util.List;

public record LaptopDetailResponse(
    Laptop laptop,
    Customer customer,
    List<SupportTicket> tickets
) {}