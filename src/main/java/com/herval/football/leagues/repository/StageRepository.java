package com.herval.football.leagues.repository;

import com.herval.football.leagues.domain.entity.Stage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface StageRepository extends JpaRepository<Stage, UUID> {
}
