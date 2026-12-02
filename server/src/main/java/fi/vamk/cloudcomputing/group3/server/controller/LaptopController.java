package fi.vamk.cloudcomputing.group3.server.controller;

import fi.vamk.cloudcomputing.group3.server.dto.LaptopDetailResponse;
import fi.vamk.cloudcomputing.group3.server.entity.Customer;
import fi.vamk.cloudcomputing.group3.server.entity.Laptop;
import fi.vamk.cloudcomputing.group3.server.repository.CustomerRepository;
import fi.vamk.cloudcomputing.group3.server.repository.LaptopRepository;
import fi.vamk.cloudcomputing.group3.server.repository.SupportTicketRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/laptops")
public class LaptopController {

    private final LaptopRepository laptopRepository;
    private final CustomerRepository customerRepository;
    private final SupportTicketRepository ticketRepository;

    public LaptopController(
            LaptopRepository laptopRepository,
            CustomerRepository customerRepository,
            SupportTicketRepository ticketRepository) {
        this.laptopRepository = laptopRepository;
        this.customerRepository = customerRepository;
        this.ticketRepository = ticketRepository;
    }

    @GetMapping("/{deviceId}")
    public LaptopDetailResponse getLaptopDetail(@PathVariable String deviceId) {
        Laptop laptop = laptopRepository.findById(deviceId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Laptop not found"));

        Customer customer = customerRepository.findById(laptop.getCustomerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owning customer not found"));

        return new LaptopDetailResponse(
                laptop,
                customer,
                ticketRepository.findByDeviceIdOrderByOpenedAtDesc(deviceId)
        );
    }
}