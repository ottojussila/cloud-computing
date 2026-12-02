package fi.vamk.cloudcomputing.group3.server.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "support_agreements")
public class SupportAgreement {

    @Id
    @Column(name = "agreement_id", length = 64)
    private String agreementId;

    @Column(name = "customer_id", length = 64, nullable = false)
    private String customerId;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "support_plan", nullable = false)
    private String supportPlan;

    @Column(name = "valid_from", nullable = false)
    private LocalDate validFrom;

    @Column(name = "valid_until", nullable = false)
    private LocalDate validUntil;

    @Column(name = "pdf_path", nullable = false)
    private String pdfPath;

    @JsonIgnore
    @Column(name = "pdf_data", nullable = false)
    private byte[] pdfData;

    public SupportAgreement() {}

    public String getAgreementId() { return agreementId; }
    public void setAgreementId(String agreementId) { this.agreementId = agreementId; }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getSupportPlan() { return supportPlan; }
    public void setSupportPlan(String supportPlan) { this.supportPlan = supportPlan; }

    public LocalDate getValidFrom() { return validFrom; }
    public void setValidFrom(LocalDate validFrom) { this.validFrom = validFrom; }

    public LocalDate getValidUntil() { return validUntil; }
    public void setValidUntil(LocalDate validUntil) { this.validUntil = validUntil; }

    public String getPdfPath() { return pdfPath; }
    public void setPdfPath(String pdfPath) { this.pdfPath = pdfPath; }

    public byte[] getPdfData() { return pdfData; }
    public void setPdfData(byte[] pdfData) { this.pdfData = pdfData; }
}