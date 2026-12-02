package fi.vamk.cloudcomputing.group3.server.repository;

import fi.vamk.cloudcomputing.group3.server.entity.Laptop;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LaptopRepository extends JpaRepository<Laptop, String> {
    List<Laptop> findByCustomerIdOrderByDeviceIdAsc(String customerId);
}