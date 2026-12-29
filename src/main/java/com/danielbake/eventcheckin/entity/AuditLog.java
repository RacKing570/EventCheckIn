package com.danielbake.eventcheckin.entity;

import com.danielbake.eventcheckin.enums.AuditAction;
import com.danielbake.eventcheckin.enums.AuditReferenceTable;
import com.danielbake.eventcheckin.validation.InputValidator;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "audit_log")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "audit_id")
    private Long auditId;

    @Column(name = "recorded_at", nullable = false, updatable = false)
    private Instant recordedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "reference_table", nullable = false, updatable = false)
    private AuditReferenceTable referenceTable;

    @Column(name = "reference_id", nullable = false, updatable = false)
    private Long referenceId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false, updatable = false)
    private Employee employee;

    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false, updatable = false)
    private AuditAction action;

    @Column(name = "reason", updatable = false)
    private String reason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approval_id", updatable = false)
    private Employee approvalEmployee;

    protected AuditLog() {
    }

    public AuditLog(Long referenceId, Employee employee, AuditAction action) {
        this(referenceId, employee, action, null, null);
    }

    public AuditLog(
            Long referenceId,
            Employee employee,
            AuditAction action,
            String reason,
            Employee approvalEmployee) {
        InputValidator.validateNotNull(referenceId, "Reference ID");
        InputValidator.validateNotNull(employee, "Employee");
        InputValidator.validateNotNull(action, "Action");

        if (action.requiresReason()) {
            InputValidator.validateNotBlank(reason, "Reason");
        } else {
            InputValidator.validateOptionalString(reason, "Reason");
        }

        this.recordedAt = Instant.now();
        this.referenceTable = action.getAuditReferenceTable();
        this.referenceId = referenceId;
        this.employee = employee;
        this.action = action;
        this.reason = reason;
        this.approvalEmployee = approvalEmployee;
    }

    public Long getAuditId() {
        return auditId;
    }

    public Instant getRecordedAt() {
        return recordedAt;
    }

    public AuditReferenceTable getReferenceTable() {
        return referenceTable;
    }

    public Long getReferenceId() {
        return referenceId;
    }

    public Employee getEmployee() {
        return employee;
    }

    public AuditAction getAction() {
        return action;
    }

    public String getReason() {
        return reason;
    }

    public Employee getApprovalEmployee() {
        return approvalEmployee;
    }
}
