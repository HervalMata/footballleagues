package com.herval.football.leagues.domain.entity;

import com.herval.football.leagues.domain.enums.TiebreakerRule;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import javax.net.ssl.SSLSession;
import java.util.UUID;

@Entity
@Table(name = "leagues")
@Data
@Getter
@Setter
public class League {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 20)
    private String code; // Ex: BRA_A, BRA_B, ENG_PL, ESP_LL

    @Column(nullable = false,  length = 100)
    private String name;

    @Column(nullable = false,  length = 50)
    private String country;

    @Enumerated(EnumType.STRING)
    @Column(name = "tiebreaker_rule", nullable = false, length = 20)
    private TiebreakerRule tiebreakerRule;
}
