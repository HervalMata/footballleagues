package com.herval.football.leagues.service;

import com.herval.football.leagues.domain.entity.Match;
import com.herval.football.leagues.domain.entity.Stage;
import com.herval.football.leagues.domain.entity.Standing;
import com.herval.football.leagues.domain.enums.MatchStatus;
import com.herval.football.leagues.domain.enums.TiebreakerRule;
import com.herval.football.leagues.repository.MatchRepository;
import com.herval.football.leagues.repository.StandingRepository;
import com.herval.football.leagues.service.tiebreaker.TiebreakerStrategy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class StandingsRecalculationService {

    private final MatchRepository matchRepository;
    private final StandingRepository standingRepository;
    private final Map<TiebreakerRule, TiebreakerStrategy> strategies;

    public StandingsRecalculationService(MatchRepository matchRepository, StandingRepository standingRepository, List<TiebreakerStrategy> strategyList) {
        this.matchRepository = matchRepository;
        this.standingRepository = standingRepository;
        this.strategies = strategyList.stream().collect(Collectors.toMap(TiebreakerStrategy::supportedRule, Function.identity()));
    }

    @Transactional
    public void recalculateStage(Stage stage, String groupName) {
        List<Standing> standings = (groupName == null)
                ? standingRepository.findByStageId(stage.getId())
                : standingRepository.findByStageIdAndGroupName(stage.getId(), groupName);

        List<Match> finishedMatches = (groupName == null)
                ? matchRepository.findByStageAndStatus(stage.getId(), MatchStatus.SCHEDULED)
                : matchRepository.findByStageIdAndGroupNameAndStatus(stage.getId(), groupName, MatchStatus.FINISHED);

        Map<UUID, Standing> mapByClub = standings.stream()
                .peek(this::resetStats)
                .collect(Collectors.toMap(s -> s.getClub().getId(), Function.identity()));

        for (Match match : finishedMatches) {
            Standing home = mapByClub.get(match.getHomeClub().getId());
            Standing away = mapByClub.get(match.getAwayClub().getId());

            if (home == null || away == null) continue;

            applyMatchResult(home, away, match.getHomeScore(), match.getAwayScore());
        }

        TiebreakerRule rule = stage.getSeason().getLeague().getTiebreakerRule();

        TiebreakerStrategy strategy = strategies.getOrDefault(rule, strategies.get(TiebreakerRule.BRAZILIAN));

        List<Standing> sorted = strategy.sort(new ArrayList<>(mapByClub.values()), finishedMatches);

        for (int i = 0; i < sorted.size(); i++) {
            sorted.get(i).setPosition(i + 1);
        }

        standingRepository.saveAll(sorted);
    }

    private void resetStats(Standing s) {
        s.setPoints(0);
        s.setPlayed(0);
        s.setWon(0);
        s.setDrawn(0);
        s.setLost(0);
        s.setGoalsFor(0);
        s.setGoalsAgainst(0);
        s.setGoalsDifference(0);
    }

    private void applyMatchResult(Standing home, Standing away, int homeGoals, int awayGoals) {
        home.setPlayed(home.getPlayed() + 1);
        away.setPlayed(away.getPlayed() + 1);

        home.setGoalsFor(home.getGoalsFor() + homeGoals);
        home.setGoalsAgainst(home.getGoalsAgainst() + awayGoals);
        home.setGoalsDifference(home.getGoalsFor() - home.getGoalsAgainst());

        away.setGoalsFor(away.getGoalsFor() + awayGoals);
        away.setGoalsAgainst(away.getGoalsAgainst() + homeGoals);
        away.setGoalsDifference(away.getGoalsFor() - away.getGoalsAgainst());

        if (homeGoals > awayGoals) {
            home.setWon(home.getWon() + 1);
            home.setPoints(home.getPoints() + 3);
            away.setLost(away.getLost() + 1);
        } else if (homeGoals < awayGoals) {
            away.setWon(away.getWon() + 1);
            away.setPoints(away.getPoints() + 3);
            home.setLost(home.getLost() + 1);
        } else {
            home.setDrawn(home.getDrawn() + 1);
            away.setDrawn(away.getDrawn() + 1);
            home.setPoints(home.getPoints() + 1);
            away.setPoints(away.getPoints() + 1);
        }
    }
}
