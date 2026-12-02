package fi.vamk.cloudcomputing.group3.server.repository;

import fi.vamk.cloudcomputing.group3.server.entity.Customer;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CustomerRepository extends JpaRepository<Customer, String> {

    @Query("""
        SELECT c FROM Customer c
        WHERE LOWER(c.customerId) LIKE LOWER(CONCAT('%', :q, '%'))
           OR LOWER(c.organisationName) LIKE LOWER(CONCAT('%', :q, '%'))
        ORDER BY c.organisationName ASC
    """)
    List<Customer> searchByIdOrName(@Param("q") String query);
}