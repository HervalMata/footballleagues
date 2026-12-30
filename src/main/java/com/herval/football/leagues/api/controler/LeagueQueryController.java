package com.herval.football.leagues.api.controler;

import com.herval.football.leagues.api.dto.LeagueResponse;
import com.herval.football.leagues.api.dto.MatchResponse;
import com.herval.football.leagues.api.dto.StageStandingsResponse;
import com.herval.football.leagues.api.dto.StandingsRowResponse;
import com.herval.football.leagues.domain.entity.Season;
import com.herval.football.leagues.domain.entity.Standing;
import com.herval.football.leagues.repository.LeagueRepository;
import com.herval.football.leagues.repository.MatchRepository;
import com.herval.football.leagues.repository.SeasonRepository;
import com.herval.football.leagues.repository.StandingRepository;
import com.herval.football.leagues.service.MatchScoreService;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1")
public class LeagueQueryController {

    private final LeagueRepository leagueRepository;
    private final SeasonRepository seasonRepository;
    private final StandingRepository standingRepository;
    private final MatchRepository matchRepository;
    private final MatchScoreService matchScoreService;

    public LeagueQueryController(LeagueRepository leagueRepository, SeasonRepository seasonRepository, StandingRepository standingRepository, MatchRepository matchRepository, MatchScoreService matchScoreService) {
        this.leagueRepository = leagueRepository;
        this.seasonRepository = seasonRepository;
        this.standingRepository = standingRepository;
        this.matchRepository = matchRepository;
        this.matchScoreService = matchScoreService;
    }

    @GetMapping("/leagues")
    public List<LeagueResponse> listLeagues() {
        Map<UUID, Season> activeSeasons = seasonRepository.findByActiveTrue().stream().collect(Collectors.toMap(
                s -> s.getLeague().getId(), s -> s, (a, b) -> a
        ));

        return leagueRepository.findAll().stream()
                .map(league -> {
                    Season season = activeSeasons.get(league.getId());
                    var summary = (season != null) ? new LeagueResponse.SeasonSummaryResponse(season.getId(),season.getYearLabel()) : null;

                    return new LeagueResponse(
                            league.getId(),
                            league.getCode(),
                            league.getName(),
                            league.getCountry(),
                            summary
                    );
                }).toList();
    }

    @GetMapping("/seasons/{seasonIs}/standings")
    public List<StageStandingsResponse> getStandings(@PathVariable UUID seasonId) {
        List<Standing> rows = standingRepository.findAllBySeasonIdWithClub(seasonId);

        // Agrupa por fase + Grupo (suporta tabela única ou múltiplos grupos da Série D)
        Map<String, List<Standing>> grouped = rows.stream().collect(Collectors.groupingBy(
                s -> s.getStage().getId() + "::" + Objects.toString(s.getGroupName(), ""), LinkedHashMap::new, Collectors.toList()
        ));

        return grouped.values().stream()
                .map(groupRows -> {
                    Standing first = groupRows.getFirst();
                    List<StandingsRowResponse> table = groupRows.stream()
                            .map(s -> new StandingsRowResponse(
                                    s.getPosition(),
                                    s.getClub().getId(),
                                    s.getClub().getName(),
                                    s.getClub().getShortName(),
                                    s.getClub().getBadge_url(),
                                    s.getPoints(),
                                    s.getPlayed(),
                                    s.getWon(),
                                    s.getDrawn(),
                                    s.getLost(),
                                    s.getGoalsFor(),
                                    s.getGoalsAgainst(),
                                    s.getGoalsDifference()
                            )).toList();

                    return new StageStandingsResponse(
                            first.getStage().getId(),
                            first.getStage().getName(),
                            first.getGroupName(),
                            table
                    );
                }).toList();
    }

    @GetMapping("/seasons/{seasonIs}/matches")
    public List<MatchResponse> getMatches(
            @PathVariable UUID seasonId,
            @RequestParam(required = false) UUID stageId,
            @RequestParam(required = false) Integer round
    ) {
        return matchRepository.findBySeasonWithFilters(
                seasonId, stageId, round
        ).stream().map(matchScoreService::toResponse).toList();
    }
}
