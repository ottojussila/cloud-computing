package fi.vamk.cloudcomputing.group3.server.controller;

import fi.vamk.cloudcomputing.group3.server.dto.CustomerDetailResponse;
import fi.vamk.cloudcomputing.group3.server.entity.Customer;
import fi.vamk.cloudcomputing.group3.server.repository.CustomerRepository;
import fi.vamk.cloudcomputing.group3.server.repository.LaptopRepository;
import fi.vamk.cloudcomputing.group3.server.repository.SupportAgreementRepository;
import fi.vamk.cloudcomputing.group3.server.repository.SupportTicketRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerRepository customerRepository;
    private final LaptopRepository laptopRepository;
    private final SupportAgreementRepository agreementRepository;
    private final SupportTicketRepository ticketRepository;

    public CustomerController(
            CustomerRepository customerRepository,
            LaptopRepository laptopRepository,
            SupportAgreementRepository agreementRepository,
            SupportTicketRepository ticketRepository) {
        this.customerRepository = customerRepository;
        this.laptopRepository = laptopRepository;
        this.agreementRepository = agreementRepository;
        this.ticketRepository = ticketRepository;
    }

    @GetMapping
    public List<Customer> searchCustomers(@RequestParam(name = "q", defaultValue = "") String q) {
        String trimmed = q.trim();
        if (trimmed.isEmpty()) {
            return customerRepository.findAll();
        }
        return customerRepository.searchByIdOrName(trimmed);
    }

    @GetMapping("/{customerId}")
    public CustomerDetailResponse getCustomerDetail(@PathVariable String customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found"));

        return new CustomerDetailResponse(
                customer,
                laptopRepository.findByCustomerIdOrderByDeviceIdAsc(customerId),
                agreementRepository.findByCustomerIdOrderByValidUntilDesc(customerId),
                ticketRepository.findByCustomerIdOrderByOpenedAtDesc(customerId)
        );
    }
}