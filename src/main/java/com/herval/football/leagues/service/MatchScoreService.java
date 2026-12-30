package com.herval.football.leagues.service;

import com.herval.football.leagues.api.dto.MatchResponse;
import com.herval.football.leagues.api.dto.UpdateScoreRequest;
import com.herval.football.leagues.domain.entity.Match;
import com.herval.football.leagues.domain.enums.MatchStatus;
import com.herval.football.leagues.repository.MatchRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class MatchScoreService {

    private final MatchRepository matchRepository;
    private final StandingsRecalculationService recalculationService;

    public MatchScoreService(MatchRepository matchRepository, StandingsRecalculationService recalculationService) {
        this.matchRepository = matchRepository;
        this.recalculationService = recalculationService;
    }

    @Transactional
    public MatchResponse updateScore(UUID matchId, UpdateScoreRequest request) {
        Match match = matchRepository.findById(matchId).orElseThrow(() -> new EntityNotFoundException("Partida não encotrada: " + matchId));

        if (!match.getVersion().equals(request.version())) {
            throw new OptimisticLockingFailureException("A partida foi atualiozada por outro usuário. Recarregue os dados");
        }

        match.setHomeScore(request.homeScore());
        match.setAwayScore(request.awayScore());
        match.setStatus(MatchStatus.FINISHED);

        Match saved = matchRepository.saveAndFlush(match);

        recalculationService.recalculateStage(saved.getStage(), saved.getGroupName());

        return toResponse(saved);
    }

    public MatchResponse toResponse(Match m) {
        return new MatchResponse(
                m.getId(),
                m.getGroupName(),
                m.getRoundNumber(),
                new MatchResponse.ClubSummary(
                        m.getHomeClub().getId(),
                        m.getHomeClub().getName(),
                        m.getHomeClub().getShortName(),
                        m.getHomeClub().getBadge_url()
                ),
                new MatchResponse.ClubSummary(
                        m.getAwayClub().getId(),
                        m.getAwayClub().getName(),
                        m.getAwayClub().getShortName(),
                        m.getAwayClub().getBadge_url()
                ),
                m.getHomeScore(),
                m.getAwayScore(),
                m.getStatus(),
                m.getMatchDate(),
                m.getVersion()
        );
    }
}
