package com.herval.football.leagues.api.dto;

import java.util.List;
import java.util.UUID;

public record StageStandingsResponse(
        UUID stageId,
        String stageName,
        String groupName,
        List<StandingsRowResponse> table
) {
}
