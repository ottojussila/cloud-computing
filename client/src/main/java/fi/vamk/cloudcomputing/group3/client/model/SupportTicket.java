package fi.vamk.cloudcomputing.group3.client.model;

import java.time.OffsetDateTime;

public record SupportTicket(
        String ticketId,
        String customerId,
        String deviceId,
        OffsetDateTime openedAt,
        String title,
        String description,
        String status,
        String resolution
) {}