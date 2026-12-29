package com.herval.football.leagues.service.tiebreaker;

import com.herval.football.leagues.domain.entity.Match;
import com.herval.football.leagues.domain.entity.Standing;
import com.herval.football.leagues.domain.enums.TiebreakerRule;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class BrazilianTiebreakerStrategy implements TiebreakerStrategy {
    @Override
    public TiebreakerRule supportedRule() {
        return TiebreakerRule.BRAZILIAN;
    }

    @Override
    public List<Standing> sort(List<Standing> standings, List<Match> matches) {
        Comparator<Standing> comparator = Comparator.comparingInt(Standing::getPoints).reversed()
                .thenComparing(Comparator.comparingInt(Standing::getWon).reversed())
                .thenComparing(Comparator.comparingInt(Standing::getGoalsDifference).reversed())
                .thenComparing(Comparator.comparingInt(Standing::getGoalsFor).reversed())
                .thenComparing((a, b) -> HeadToHeadHelper.compareHeadToHead(a, b, matches))
                .thenComparing(s -> s.getClub().getName());
        return standings.stream().sorted(comparator).toList();
    }
}
