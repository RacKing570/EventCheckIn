package com.danielbake.eventcheckin.entity;

import com.danielbake.eventcheckin.validation.InputValidator;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "reversal_log")
public class ReversalLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reversal_id")
    private Long reversalId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "manager_id", nullable = false, updatable = false)
    private Employee manager;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pickup_id", nullable = false, updatable = false, unique = true)
    private PickupLog pickupLog;

    @Column(name = "reason", nullable = false, updatable = false)
    private String reason;

    @Column(name = "reversed_at", nullable = false, updatable = false)
    private Instant reversedAt;

    protected ReversalLog() {
    }

    public ReversalLog(Employee manager, PickupLog pickupLog, String reason) {
        InputValidator.validateNotNull(manager, "Manager");
        InputValidator.validateNotNull(pickupLog, "Pickup log");
        InputValidator.validateNotBlank(reason, "Reason");

        Instant now = Instant.now();
        if (!now.isAfter(pickupLog.getPickedUpAt())) {
            throw new IllegalArgumentException("The reversal time must be after the pickup time.");
        }

        this.manager = manager;
        this.pickupLog = pickupLog;
        this.reason = reason;
        this.reversedAt = now;
    }

    public Long getReversalId() {
        return reversalId;
    }

    public Employee getManager() {
        return manager;
    }

    public PickupLog getPickupLog() {
        return pickupLog;
    }

    public String getReason() {
        return reason;
    }

    public Instant getReversedAt() {
        return reversedAt;
    }
}
