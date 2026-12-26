package com.aialert.model;

import jakarta.persistence.*;

@Entity
@Table(name = "known_faces")

public class KnownFace {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;

    @Column(columnDefinition = "Text")
    private String embedding;

    protected KnownFace() {

    }

    public KnownFace(String name,String embedding){
        this.name = name;
        this.embedding = embedding;
    }

    public Long getId(){
        return id;
    }
    public String getName(){
        return name;
    }
    public String getEmbedding(){
        return embedding;
    }

}