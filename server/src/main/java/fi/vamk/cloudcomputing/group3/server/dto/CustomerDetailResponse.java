package fi.vamk.cloudcomputing.group3.server.dto;

import fi.vamk.cloudcomputing.group3.server.entity.Customer;
import fi.vamk.cloudcomputing.group3.server.entity.Laptop;
import fi.vamk.cloudcomputing.group3.server.entity.SupportAgreement;
import fi.vamk.cloudcomputing.group3.server.entity.SupportTicket;
import java.util.List;

public record CustomerDetailResponse(
    Customer customer,
    List<Laptop> laptops,
    List<SupportAgreement> agreements,
    List<SupportTicket> tickets
) {}