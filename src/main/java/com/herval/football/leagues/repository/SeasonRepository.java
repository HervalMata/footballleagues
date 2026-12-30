package com.herval.football.leagues.repository;

import com.herval.football.leagues.domain.entity.Season;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SeasonRepository extends JpaRepository<Season, UUID> {
    @EntityGraph(attributePaths = "league")
    List<Season> findByActiveTrue();
}
