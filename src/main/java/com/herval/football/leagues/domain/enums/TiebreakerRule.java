package com.herval.football.leagues.domain.enums;

public enum TiebreakerRule {
    BRAZILIAN, // Pts -> Vitórias -> SG -> GP -> Confronto Direto
    UEFA_HEAD_TO_HEAD, // Pts -> Confronto Direto -> SG -> GP (LaLiga, Serie A, Ligue 1)
    GOAL_DIFFERENCE_FIRST, // Pts -> SG -> GP -> Confronto Direto (Premier League, Bundesliga, Liga Portugal)
}