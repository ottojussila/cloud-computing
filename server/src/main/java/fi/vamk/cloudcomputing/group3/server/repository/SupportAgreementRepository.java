package fi.vamk.cloudcomputing.group3.server.repository;

import fi.vamk.cloudcomputing.group3.server.entity.SupportAgreement;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupportAgreementRepository extends JpaRepository<SupportAgreement, String> {
    List<SupportAgreement> findByCustomerIdOrderByValidUntilDesc(String customerId);
}