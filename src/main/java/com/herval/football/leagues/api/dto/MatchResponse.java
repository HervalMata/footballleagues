package com.herval.football.leagues.api.dto;

import com.herval.football.leagues.domain.enums.MatchStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record MatchResponse(
        UUID id,
        String groupName,
        int roundNumber,
        ClubSummary homeClub,
        ClubSummary awayClub,
        Integer homeScore,
        Integer awayScore,
        MatchStatus status,
        OffsetDateTime matchDate,
        Long version
) {
    public record ClubSummary(
            UUID id,
            String name,
            String shortName,
            String badgeUrl
    ) {
    }
}
