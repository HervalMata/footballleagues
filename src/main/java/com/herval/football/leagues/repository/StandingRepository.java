package com.herval.football.leagues.repository;

import com.herval.football.leagues.domain.entity.Standing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface StandingRepository extends JpaRepository<Standing, UUID> {
    @Query("SELECT s FROM Standing s JOIN FETCH s.club JOIN FETCH s.stage st WHERE st.season.id = :seasonId ORDER BY st.stageOrder ASC, s.groupName ASC NULLS FIRST, s.position ASC")
    List<Standing> findAllBySeasonIdWithClub(UUID seasonId);

    List<Standing> findByStageId(UUID stageId);

    List<Standing> findByStageIdAndGroupName(UUID stageId, String groupName);
}
