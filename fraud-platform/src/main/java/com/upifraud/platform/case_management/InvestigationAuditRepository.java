package com.upifraud.platform.case_management;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvestigationAuditRepository extends JpaRepository<InvestigationAuditEvent, Long> {
    List<InvestigationAuditEvent> findByCaseIdOrderByCreatedAtAscEventIdAsc(Long caseId);
}
