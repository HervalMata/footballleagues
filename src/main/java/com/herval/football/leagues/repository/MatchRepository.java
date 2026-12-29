package com.herval.football.leagues.repository;

import com.herval.football.leagues.domain.entity.Match;
import com.herval.football.leagues.domain.enums.MatchStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MatchRepository extends JpaRepository<Match, UUID> {
    List<Match> findByStageAndStatus(UUID stageId, MatchStatus status);

    List<Match> findByStageIdAndGroupNameAndStatus(UUID stageId, String groupName, MatchStatus status);
}
