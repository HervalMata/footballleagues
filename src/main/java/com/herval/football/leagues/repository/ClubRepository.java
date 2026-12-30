package com.herval.football.leagues.repository;

import com.herval.football.leagues.domain.entity.Club;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ClubRepository extends JpaRepository<Club, UUID> {
}
