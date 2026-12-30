package com.herval.football.leagues.repository;

import com.herval.football.leagues.domain.entity.League;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface LeagueRepository extends JpaRepository<League, UUID> {
}
