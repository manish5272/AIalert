package com.aialert.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "events")
public class Event {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String label;
    private Instant createdAt = Instant.now();
    @Column(columnDefinition = "MEDIUMTEXT")
    private String snapshot;

    protected Event() {}

    public Event(String label, String snapshot) {
        this.label = label;
        this.snapshot = snapshot;
    }

    public Long getId() { return id; }
    public String getLabel() { return label; }
    public Instant getCreatedAt() { return createdAt; }
    public String getSnapshot() { return snapshot; }
}