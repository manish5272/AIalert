package com.aialert;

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
    private String snapshot; // small JPEG as base64
}
