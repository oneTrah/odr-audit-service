package com.onetrah.audit.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CertificateRequest {

    private String caseReferenceId;

    @NotNull(message = "From date is required")
    private LocalDateTime fromDate;

    @NotNull(message = "To date is required")
    private LocalDateTime toDate;

    private Long generatedBy;
}
