package com.herval.football.leagues.domain.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.UUID;

@Entity
@Table(name = "seasons")
@Data
public class Season {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "league_id")
    private League league;

    @Column(name = "year_label", nullable = false, length = 20)
    private String yearLabel; // Ex: "2026" ou "2026/2027"

    @Column(nullable = false)
    private boolean active;
}
