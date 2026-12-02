package fi.vamk.cloudcomputing.group3.server.repository;

import fi.vamk.cloudcomputing.group3.server.entity.SupportTicket;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupportTicketRepository extends JpaRepository<SupportTicket, String> {
    List<SupportTicket> findByCustomerIdOrderByOpenedAtDesc(String customerId);
    List<SupportTicket> findByDeviceIdOrderByOpenedAtDesc(String deviceId);
}