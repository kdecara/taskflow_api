package com.taskflow.taskflow.domain;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "exception_comments")
public class ExceptionComment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The case this comment belongs to
    @ManyToOne
    @JoinColumn(name = "exception_id")
    private TradeException exceptionCase;

    // Who wrote it
    @ManyToOne
    @JoinColumn(name = "author_user_id")
    private User author;

    @Column(length = 2000)
    private String message;

    private Instant createdAt;

    public ExceptionComment() { }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TradeException getExceptionCase() {
        return exceptionCase;
    }

    public void setExceptionCase(TradeException exceptionCase) {
        this.exceptionCase = exceptionCase;
    }

    public User getAuthor() {
        return author;
    }

    public void setAuthor(User author) {
        this.author = author;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}

