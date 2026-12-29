package com.herval.football.leagues.repository;

import com.herval.football.leagues.domain.entity.Standing;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface StandingRepository extends JpaRepository<Standing, UUID> {
    List<Standing> findByStageId(UUID stageId);

    List<Standing> findByStageIdAndGroupName(UUID stageId, String groupName);
}
