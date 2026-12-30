package com.herval.football.leagues.api.dto;

import java.util.UUID;

public record LeagueResponse(
        UUID id,
        String code,
        String name,
        String country,
        SeasonSummaryResponse activeSearch
) {
    public record SeasonSummaryResponse(UUID id, String yearLabel) {}
}
