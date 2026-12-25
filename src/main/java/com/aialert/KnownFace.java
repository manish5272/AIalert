package com.aialert;

import jakarta.persistence.*;

@Entity
@Table(name = "known_faces")
public class KnownFace {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    @Column(columnDefinition = "TEXT")
    private String embedding; // JSON array of numbers
}
