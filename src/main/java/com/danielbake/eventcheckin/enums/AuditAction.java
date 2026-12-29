package com.danielbake.eventcheckin.enums;

public enum AuditAction {
    EVENT_CREATED(AuditReferenceTable.EVENT),
    EVENT_UPDATED(AuditReferenceTable.EVENT),
    EVENT_CANCELLED(AuditReferenceTable.EVENT, true),
    EVENT_COMPLETED(AuditReferenceTable.EVENT),
    EVENT_OPENED(AuditReferenceTable.EVENT),
    EVENT_ARCHIVED(AuditReferenceTable.EVENT),
    EVENT_CSV_IMPORT_SUCCEEDED(AuditReferenceTable.EVENT),
    EVENT_CSV_IMPORT_PARTIALLY_SUCCEEDED(AuditReferenceTable.EVENT),
    EVENT_CSV_IMPORT_FAILED(AuditReferenceTable.EVENT),
    EMPLOYEE_CREATED(AuditReferenceTable.EMPLOYEE),
    EMPLOYEE_UPDATED(AuditReferenceTable.EMPLOYEE),
    EMPLOYEE_DEACTIVATED(AuditReferenceTable.EMPLOYEE),
    EMPLOYEE_REACTIVATED(AuditReferenceTable.EMPLOYEE),
    EMPLOYEE_ROLE_CHANGED(AuditReferenceTable.EMPLOYEE),
    EMPLOYEE_PASSWORD_CHANGED(AuditReferenceTable.EMPLOYEE),
    EMPLOYEE_PASSWORD_RESET(AuditReferenceTable.EMPLOYEE),
    REGISTRATION_PICKED_UP(AuditReferenceTable.REGISTRATION),
    REGISTRATION_PICKUP_REVERSED(AuditReferenceTable.REGISTRATION, true),
    REGISTRATION_MANUALLY_CREATED(AuditReferenceTable.REGISTRATION),
    REGISTRATION_UPDATED(AuditReferenceTable.REGISTRATION);

    private final AuditReferenceTable table;
    private final boolean requireReason;

    AuditAction(AuditReferenceTable table) {
        this(table, false);
    }

    AuditAction(AuditReferenceTable table, boolean requireReason) {
        this.table = table;
        this.requireReason = requireReason;
    }

    public AuditReferenceTable getAuditReferenceTable() {
        return table;
    }

    public boolean requiresReason() {
        return requireReason;
    }
}
