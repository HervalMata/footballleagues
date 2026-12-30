package com.herval.football.leagues.repository;

import com.herval.football.leagues.domain.entity.Match;
import com.herval.football.leagues.domain.enums.MatchStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface MatchRepository extends JpaRepository<Match, UUID> {
    @Query("SELECT m FROM Match m JOIN FETCH m.homeClub JOIN FETCH m.awayClub JOIN FETCH m.stage st WHERE st.season.id = :seasonId AND (:stageId IS NULL OR st.id = :stageId) AND (:round IS  NULL OR m.roundNumber = :round) ORDER BY st.stageOrder ASC, m.roundNumber ASC, m.matchDate ASC NULLS LAST")
    List<Match> findBySeasonWithFilters(UUID seasonId, UUID stageId, Integer round);
    List<Match> findByStageAndStatus(UUID stageId, MatchStatus status);

    List<Match> findByStageIdAndGroupNameAndStatus(UUID stageId, String groupName, MatchStatus status);

    List<Match> findByStageId(UUID stageId);

    List<Match> findByStageIdAndGroupName(UUID stageId, String groupName);
}
