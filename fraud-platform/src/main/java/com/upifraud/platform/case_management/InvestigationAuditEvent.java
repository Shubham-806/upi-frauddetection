package com.upifraud.platform.case_management;

import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "investigation_audit_events")
@Getter
@Setter
public class InvestigationAuditEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "event_id")
    private Long eventId;

    @Column(name = "case_id", nullable = false)
    private Long caseId;

    @Column(name = "action_type", nullable = false, length = 40)
    private String actionType;

    @Column(name = "previous_value", columnDefinition = "text")
    private String previousValue;

    @Column(name = "new_value", columnDefinition = "text")
    private String newValue;

    @Column(name = "investigator_identifier", length = 100)
    private String investigatorIdentifier;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
