package com.example.timecapsule.capsule;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** A message that stays hidden until {@code opensAt}. Its contents never change once sealed. */
@Entity
@Table(name = "capsules")
public class Capsule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false, length = 200)
    private String title;

    @Column(nullable = false, updatable = false, columnDefinition = "TEXT")
    private String message;

    @Column(name = "opens_at", nullable = false, updatable = false)
    private Instant opensAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /** Changed only by {@link CapsuleRepository#addHeart}. */
    @Column(nullable = false, updatable = false)
    private long hearts;

    protected Capsule() {
        // for JPA
    }

    public Capsule(String title, String message, Instant opensAt, Instant createdAt) {
        this.title = title;
        this.message = message;
        this.opensAt = opensAt;
        this.createdAt = createdAt;
    }

    public boolean isSealedAt(Instant now) {
        return now.isBefore(opensAt);
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public Instant getOpensAt() { return opensAt; }
    public Instant getCreatedAt() { return createdAt; }
    public long getHearts() { return hearts; }
}
