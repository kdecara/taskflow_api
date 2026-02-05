package com.taskflow.taskflow.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;

import java.time.Instant;

@Entity
@Table(name = "trade_exceptions")
public class TradeException {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String description;

    @Enumerated(EnumType.STRING)
    private Status status;

    @Enumerated(EnumType.STRING)
    private Priority priority;

    private Instant createdAt;
    private Instant updatedAt;
    private Instant resolvedAt;

    private Instant slaDueAt;
    private Instant slaBreachedAt; // optional

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to_user_id")
    private User assignedTo;

    public void setTitle(@NotEmpty String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public Status getStatus() {
        return status;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setCreatedAt(Instant now) {
        this.createdAt = now;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setUpdatedAt(Instant now) {
        this.updatedAt = now;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public User getAssignedTo() {
        return assignedTo;
    }

    public enum Status { OPEN, RESOLVED }
    public enum Priority { LOW, MEDIUM, HIGH }
}
