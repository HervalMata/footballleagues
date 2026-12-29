package com.herval.football.leagues.service.tiebreaker;

import com.herval.football.leagues.domain.entity.Match;
import com.herval.football.leagues.domain.entity.Standing;
import com.herval.football.leagues.domain.enums.TiebreakerRule;

import java.util.List;

public interface TiebreakerStrategy {

    TiebreakerRule supportedRule();
    List<Standing> sort(List<Standing> standings, List<Match> finishedMatches);
}
