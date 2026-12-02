package fi.vamk.cloudcomputing.group3.server.controller;

import fi.vamk.cloudcomputing.group3.server.entity.SupportAgreement;
import fi.vamk.cloudcomputing.group3.server.repository.SupportAgreementRepository;
import java.nio.file.Paths;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/agreements")
public class AgreementController {

    private final SupportAgreementRepository agreementRepository;

    public AgreementController(SupportAgreementRepository agreementRepository) {
        this.agreementRepository = agreementRepository;
    }

    @GetMapping("/{agreementId}/pdf")
    public ResponseEntity<Resource> downloadAgreementPdf(@PathVariable String agreementId) {
        SupportAgreement agreement = agreementRepository.findById(agreementId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agreement not found"));

        String filename = Paths.get(agreement.getPdfPath()).getFileName().toString();
        Resource resource = new ByteArrayResource(agreement.getPdfData());

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .body(resource);
    }
}