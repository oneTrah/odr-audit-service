package com.onetrah.audit.service;

import com.onetrah.audit.dto.CertificateRequest;
import com.onetrah.audit.entity.AuditLog;
import com.onetrah.audit.entity.Certificate;
import com.onetrah.audit.repository.AuditLogRepository;
import com.onetrah.audit.repository.CertificateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CertificateService {

    private final AuditLogRepository auditLogRepository;
    private final CertificateRepository certificateRepository;
    private final HashService hashService;

    private static final DateTimeFormatter IST_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    @Transactional
    public Certificate generateCertificate(CertificateRequest request) {
        // 1. Fetch audit records in date range, optionally filtered by case
        List<AuditLog> records;
        if (request.getCaseReferenceId() != null && !request.getCaseReferenceId().isBlank()) {
            records = auditLogRepository.findByCaseReferenceIdAndTimestampIstBetweenOrderByIdAsc(
                    request.getCaseReferenceId(), request.getFromDate(), request.getToDate());
        } else {
            records = auditLogRepository.findByTimestampIstBetweenOrderByIdAsc(
                    request.getFromDate(), request.getToDate());
        }

        // 2. Verify hash chain integrity
        boolean chainValid = hashService.verifyChain(records);

        // 3. Generate certificate reference
        String certificateRef = "CERT-" + UUID.randomUUID().toString()
                .replace("-", "")
                .substring(0, 12)
                .toUpperCase();

        String firstHash = records.isEmpty() ? null : records.get(0).getCurrentHash();
        String lastHash = records.isEmpty() ? null : records.get(records.size() - 1).getCurrentHash();

        LocalDateTime generatedAt = LocalDateTime.now(ZoneId.of("Asia/Kolkata"));

        // 4. Generate formal Section 65B certificate body
        String certificateBody = buildCertificateBody(
                certificateRef,
                request.getFromDate(),
                request.getToDate(),
                records.size(),
                firstHash,
                lastHash,
                chainValid,
                generatedAt,
                request.getCaseReferenceId()
        );

        // 5. Save certificate
        Certificate certificate = Certificate.builder()
                .certificateRef(certificateRef)
                .generatedBy(request.getGeneratedBy())
                .caseReferenceId(request.getCaseReferenceId())
                .fromDate(request.getFromDate())
                .toDate(request.getToDate())
                .totalRecords(records.size())
                .firstHash(firstHash)
                .lastHash(lastHash)
                .chainValid(chainValid)
                .certificateBody(certificateBody)
                .build();

        return certificateRepository.save(certificate);
    }

    public Optional<Certificate> getCertificateByRef(String certificateRef) {
        return certificateRepository.findByCertificateRef(certificateRef);
    }

    public List<Certificate> getCertificatesByCase(String caseReferenceId) {
        return certificateRepository.findByCaseReferenceId(caseReferenceId);
    }

    private String buildCertificateBody(
            String certificateRef,
            LocalDateTime fromDate,
            LocalDateTime toDate,
            int totalRecords,
            String firstHash,
            String lastHash,
            boolean chainValid,
            LocalDateTime generatedAt,
            String caseReferenceId
    ) {
        StringBuilder sb = new StringBuilder();
        sb.append("==========================================================\n");
        sb.append("       CERTIFICATE UNDER SECTION 65B\n");
        sb.append("       INDIAN EVIDENCE ACT, 1872\n");
        sb.append("==========================================================\n\n");

        sb.append("Certificate Reference : ").append(certificateRef).append("\n");
        sb.append("Platform              : OneTrah ODR Platform\n");

        if (caseReferenceId != null && !caseReferenceId.isBlank()) {
            sb.append("Case Reference        : ").append(caseReferenceId).append("\n");
        }

        sb.append("Period Covered        : ").append(fromDate.format(IST_FORMATTER))
                .append(" to ").append(toDate.format(IST_FORMATTER)).append(" IST\n");
        sb.append("Total Records         : ").append(totalRecords).append("\n");
        sb.append("First Record Hash     : ").append(firstHash != null ? firstHash : "N/A").append("\n");
        sb.append("Last Record Hash      : ").append(lastHash != null ? lastHash : "N/A").append("\n");
        sb.append("Chain Integrity       : ").append(chainValid ? "VALID" : "INVALID").append("\n\n");

        sb.append("----------------------------------------------------------\n\n");

        sb.append("I hereby certify that the electronic records contained in the OneTrah ");
        sb.append("Online Dispute Resolution Platform's audit log for the period ");
        sb.append(fromDate.format(IST_FORMATTER)).append(" to ").append(toDate.format(IST_FORMATTER));
        sb.append(" are produced from a computer system that was operating properly ");
        sb.append("during the said period, and the records are true and accurate ");
        sb.append("reproductions of the original electronic data. This certificate ");
        sb.append("is issued in compliance with Section 65B of the Indian Evidence ");
        sb.append("Act, 1872.\n\n");

        sb.append("Generated At          : ").append(generatedAt.format(IST_FORMATTER)).append(" IST\n\n");

        sb.append("==========================================================\n");

        return sb.toString();
    }
}
