package com.onetrah.audit.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "certificates", schema = "audit")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Certificate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "certificate_ref", length = 50, unique = true)
    private String certificateRef;

    @Column(name = "generated_by")
    private Long generatedBy;

    @Column(name = "case_reference_id", length = 50)
    private String caseReferenceId;

    @Column(name = "from_date")
    private LocalDateTime fromDate;

    @Column(name = "to_date")
    private LocalDateTime toDate;

    @Column(name = "total_records")
    private Integer totalRecords;

    @Column(name = "first_hash", length = 64)
    private String firstHash;

    @Column(name = "last_hash", length = 64)
    private String lastHash;

    @Column(name = "chain_valid")
    private Boolean chainValid;

    @Column(name = "certificate_body", columnDefinition = "TEXT")
    private String certificateBody;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;
}
