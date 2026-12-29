package com.danielbake.eventcheckin.entity;

import com.danielbake.eventcheckin.enums.EventStatus;
import com.danielbake.eventcheckin.enums.RegistrationTicketType;
import com.danielbake.eventcheckin.validation.InputValidator;
import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

@Entity
@Table(
        name = "registration",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_registration_event_imported_id",
                columnNames = {"imported_id", "event_id"}
        )
)
public class Registration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "registration_id")
    private Long registrationId;

    @Column(name = "imported_id", nullable = false)
    private String importedId;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(name = "phone", length = 31)
    private String phone;

    @Column(name = "email", nullable = false)
    private String email;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false, updatable = false)
    private Event event;

    @Column(name = "registration_at", nullable = false)
    private LocalDate registrationAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "ticket_type", nullable = false, length = 31)
    private RegistrationTicketType ticketType;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Registration() {
    }

    public Registration(
            String importedId,
            String firstName,
            String lastName,
            String email,
            Event event,
            LocalDate registrationAt,
            RegistrationTicketType ticketType) {
        this(importedId, firstName, lastName, null, email, event, registrationAt, ticketType);
    }

    public Registration(
            String importedId,
            String firstName,
            String lastName,
            String phone,
            String email,
            Event event,
            LocalDate registrationAt,
            RegistrationTicketType ticketType) {
        InputValidator.validateNotBlank(importedId, "Imported ID");
        InputValidator.validateNotBlank(firstName, "First Name");
        InputValidator.validateNotBlank(lastName, "Last Name");
        InputValidator.validateEmail(email);
        InputValidator.validateNotNull(event, "Event");
        InputValidator.validateNotNull(registrationAt, "Registration Date");
        InputValidator.validateNotNull(ticketType, "Ticket Type");
        InputValidator.validateOptionalString(phone, "Phone");

        if (LocalDate.now().isBefore(registrationAt)) {
            throw new IllegalArgumentException("Registration date cannot be in the future.");
        }

        this.importedId = importedId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.email = email;
        this.event = event;
        this.registrationAt = registrationAt;
        this.ticketType = ticketType;
        this.createdAt = Instant.now();
    }

    public Long getRegistrationId() {
        return registrationId;
    }

    public String getImportedId() {
        return importedId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public Event getEvent() {
        return event;
    }

    public LocalDate getRegistrationAt() {
        return registrationAt;
    }

    public RegistrationTicketType getTicketType() {
        return ticketType;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public boolean setFirstName(String firstName) {
        validateEditableState();
        InputValidator.validateNotBlank(firstName, "First Name");

        if (Objects.equals(this.firstName, firstName)) {
            return false;
        }

        this.firstName = firstName;
        return true;
    }

    public boolean setLastName(String lastName) {
        validateEditableState();
        InputValidator.validateNotBlank(lastName, "Last Name");

        if (Objects.equals(this.lastName, lastName)) {
            return false;
        }

        this.lastName = lastName;
        return true;
    }

    public boolean setPhone(String phone) {
        validateEditableState();
        InputValidator.validateOptionalString(phone, "Phone");

        if (Objects.equals(this.phone, phone)) {
            return false;
        }

        this.phone = phone;
        return true;
    }

    public boolean setEmail(String email) {
        validateEditableState();
        InputValidator.validateEmail(email);

        if (Objects.equals(this.email, email)) {
            return false;
        }

        this.email = email;
        return true;
    }

    public boolean changeTicketType(RegistrationTicketType ticketType) {
        validateEditableState();
        InputValidator.validateNotNull(ticketType, "Ticket Type");

        if (this.ticketType == ticketType) {
            return false;
        }

        this.ticketType = ticketType;
        return true;
    }

    private void validateEditableState() {
        EventStatus eventStatus = event.getStatus();
        if (eventStatus == EventStatus.UPCOMING || eventStatus == EventStatus.ACTIVE) {
            return;
        }
        if (eventStatus == EventStatus.COMPLETED
                && Instant.now().isBefore(event.getCompletionAt().plus(7, ChronoUnit.DAYS))) {
            return;
        }
        throw new IllegalStateException("The registration correction period is closed.");
    }
}
