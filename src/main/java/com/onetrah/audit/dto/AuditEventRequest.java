package com.onetrah.audit.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditEventRequest {

    private String eventType;

    private String eventCategory;

    @NotBlank(message = "Source service is required")
    private String sourceService;

    private Long actorId;

    private String actorEmail;

    private String actorRole;

    private String actorIp;

    private String resourceType;

    private String resourceId;

    private String caseReferenceId;

    @NotBlank(message = "Description is required")
    private String description;

    private Map<String, Object> metadata;
}
