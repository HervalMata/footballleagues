package com.herval.football.leagues.domain.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.UUID;

@Entity
@Table(name = "clubs")
@Data
public class Club {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false,  length = 100)
    private String name;

    @Column(name = "short_name", nullable = false,  length = 10)
    private String shortName;

    @Column(nullable = false,  length = 50)
    private String country;

    @Column(name = "badge_url")
    private String badge_url;
}
