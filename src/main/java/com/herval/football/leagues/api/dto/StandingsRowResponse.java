package com.herval.football.leagues.api.dto;

import java.util.UUID;

public record StandingsRowResponse(
        int position,
        UUID clubId,
        String clubName,
        String shortName,
        String badgeUrl,
        int points,
        int played,
        int won,
        int drawn,
        int lost,
        int goalsFor,
        int goalsAgainst,
        int goalsDifference
) {
}
