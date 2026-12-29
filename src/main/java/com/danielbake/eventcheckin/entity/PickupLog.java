package com.danielbake.eventcheckin.entity;

import com.danielbake.eventcheckin.validation.InputValidator;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "pickup_log")
public class PickupLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pickup_id")
    private Long pickupId;

    @Column(name = "picked_up_at", nullable = false, updatable = false)
    private Instant pickedUpAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false, updatable = false)
    private Employee employee;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "registration_id", nullable = false, updatable = false)
    private Registration registration;

    protected PickupLog() {
    }

    public PickupLog(Employee employee, Registration registration) {
        InputValidator.validateNotNull(employee, "Employee");
        InputValidator.validateNotNull(registration, "Registration");

        this.pickedUpAt = Instant.now();
        this.employee = employee;
        this.registration = registration;
    }

    public Long getPickupId() {
        return pickupId;
    }

    public Instant getPickedUpAt() {
        return pickedUpAt;
    }

    public Employee getEmployee() {
        return employee;
    }

    public Registration getRegistration() {
        return registration;
    }
}
