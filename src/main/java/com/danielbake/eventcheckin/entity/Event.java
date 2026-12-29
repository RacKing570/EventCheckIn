package com.danielbake.eventcheckin.entity;

import com.danielbake.eventcheckin.enums.EventStatus;
import com.danielbake.eventcheckin.validation.InputValidator;
import jakarta.persistence.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

@Entity
@Table(name = "event")
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "event_id")
    private Long eventId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description", nullable = false)
    private String description;

    @Column(name = "location", nullable = false)
    private String location;

    @Column(name = "creation_at", nullable = false)
    private Instant createdAt;

    @Column(name = "start_at", nullable = false)
    private Instant startAt;

    @Column(name = "end_at", nullable = false)
    private Instant endAt;

    @Column(name = "opened_at")
    private Instant openedAt;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    @Column(name = "completion_at")
    private Instant completionAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false, updatable = false)
    private Employee createdBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 31)
    private EventStatus status = EventStatus.UPCOMING;

    protected Event() {
    }

    public Event(
            String name,
            String description,
            String location,
            Instant startAt,
            Instant endAt,
            Employee createdBy) {
        InputValidator.validateNotBlank(name, "Name");
        InputValidator.validateNotBlank(description, "Description");
        InputValidator.validateNotBlank(location, "Location");
        InputValidator.validateNotNull(createdBy, "Event creator");

        createdAt = Instant.now();
        validateSchedule(startAt, endAt);

        this.name = name;
        this.description = description;
        this.location = location;
        this.startAt = startAt;
        this.endAt = endAt;
        this.createdBy = createdBy;
    }

    public Long getEventId() {
        return eventId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getLocation() {
        return location;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getStartAt() {
        return startAt;
    }

    public Instant getEndAt() {
        return endAt;
    }

    public Instant getOpenedAt() {
        return openedAt;
    }

    public Instant getCancelledAt() {
        return cancelledAt;
    }

    public Instant getCompletionAt() {
        return completionAt;
    }

    public Employee getCreatedBy() {
        return createdBy;
    }

    public EventStatus getStatus() {
        return status;
    }

    public boolean setName(String name) {
        validateEditableState();
        InputValidator.validateNotBlank(name, "Name");

        if (Objects.equals(this.name, name)) {
            return false;
        }

        this.name = name;
        return true;
    }

    public boolean setDescription(String description) {
        validateEditableState();
        InputValidator.validateNotBlank(description, "Description");

        if (Objects.equals(this.description, description)) {
            return false;
        }

        this.description = description;
        return true;
    }

    public boolean setLocation(String location) {
        validateEditableState();
        InputValidator.validateNotBlank(location, "Location");

        if (Objects.equals(this.location, location)) {
            return false;
        }

        this.location = location;
        return true;
    }

    public boolean reschedule(Instant start, Instant end) {
        validateEditableState();
        validateSchedule(start, end);

        if (status == EventStatus.ACTIVE && !start.equals(this.startAt)) {
            throw new IllegalStateException("An active event's start time cannot change.");
        }

        if (start.equals(this.startAt) && end.equals(this.endAt)) {
            return false;
        }

        this.startAt = start;
        this.endAt = end;
        return true;
    }

    public boolean open() {
        if (status == EventStatus.ACTIVE) {
            return false;
        }
        if (status != EventStatus.UPCOMING) {
            throw new IllegalStateException("Event must be Upcoming to open.");
        }

        Instant now = Instant.now();
        if (createdAt.compareTo(now) >= 0) {
            throw new IllegalStateException("Check-in must open after event creation.");
        }

        status = EventStatus.ACTIVE;
        openedAt = now;
        return true;
    }

    public boolean complete() {
        if (status == EventStatus.COMPLETED) {
            return false;
        }
        if (status != EventStatus.ACTIVE) {
            throw new IllegalStateException("Event must be Active to complete.");
        }

        Instant now = Instant.now();
        if (openedAt.compareTo(now) >= 0) {
            throw new IllegalStateException("Completion must follow check-in opening.");
        }

        status = EventStatus.COMPLETED;
        completionAt = now;
        return true;
    }

    public boolean cancel() {
        if (status == EventStatus.CANCELLED) {
            return false;
        }
        if (status != EventStatus.UPCOMING && status != EventStatus.ACTIVE) {
            throw new IllegalStateException("Event must be Upcoming or Active to cancel.");
        }

        Instant now = Instant.now();
        if (status == EventStatus.UPCOMING && createdAt.compareTo(now) >= 0) {
            throw new IllegalStateException("Cancellation must follow event creation.");
        }
        if (status == EventStatus.ACTIVE && openedAt.compareTo(now) >= 0) {
            throw new IllegalStateException("Cancellation must follow check-in opening.");
        }

        status = EventStatus.CANCELLED;
        cancelledAt = now;
        return true;
    }

    public boolean archive() {
        if (status == EventStatus.ARCHIVED) {
            return false;
        }
        if (status != EventStatus.COMPLETED) {
            throw new IllegalStateException("Event must be Completed to archive.");
        }

        Instant now = Instant.now();
        if (completionAt.plus(7, ChronoUnit.DAYS).compareTo(now) > 0) {
            throw new IllegalStateException("Archiving requires seven days since completion.");
        }

        status = EventStatus.ARCHIVED;
        return true;
    }

    private void validateEditableState() {
        if (status != EventStatus.UPCOMING && status != EventStatus.ACTIVE) {
            throw new IllegalStateException("Event is read-only.");
        }
    }

    private void validateSchedule(Instant start, Instant end) {
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end times are required.");
        }
        if (createdAt.compareTo(start) >= 0) {
            throw new IllegalArgumentException("The start time must be after event creation.");
        }
        if (start.compareTo(end) >= 0) {
            throw new IllegalArgumentException("The end time must be after the start time.");
        }
    }
}
