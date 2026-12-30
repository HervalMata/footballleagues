package com.herval.football.leagues.service;

import com.herval.football.leagues.api.dto.GenerateFixtureRequest;
import com.herval.football.leagues.domain.entity.Club;
import com.herval.football.leagues.domain.entity.Match;
import com.herval.football.leagues.domain.entity.Stage;
import com.herval.football.leagues.domain.entity.Standing;
import com.herval.football.leagues.domain.enums.MatchStatus;
import com.herval.football.leagues.repository.ClubRepository;
import com.herval.football.leagues.repository.MatchRepository;
import com.herval.football.leagues.repository.StageRepository;
import com.herval.football.leagues.repository.StandingRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class FixtureGeneratorService {
    private final StageRepository stageRepository;
    private final ClubRepository clubRepository;
    private final MatchRepository matchRepository;
    private final StandingRepository standingRepository;

    public FixtureGeneratorService(StageRepository stageRepository, ClubRepository clubRepository, MatchRepository matchRepository, StandingRepository standingRepository) {
        this.stageRepository = stageRepository;
        this.clubRepository = clubRepository;
        this.matchRepository = matchRepository;
        this.standingRepository = standingRepository;
    }

    @Transactional
    public int generateRoundRobin(UUID stageId, @Valid GenerateFixtureRequest request) {
        Stage stage = stageRepository.findById(stageId)
                .orElseThrow(() -> new EntityNotFoundException("Fase não encontrada: " + stageId));

        String groupName = (request.groupName() != null && !request.groupName().isBlank()) ? request.groupName().trim() : null;

        boolean alreadyExists = (groupName == null) ? !matchRepository.findByStageId(stageId).isEmpty() : !matchRepository.findByStageIdAndGroupName(stageId, groupName).isEmpty();

        if (alreadyExists) {
            throw new IllegalArgumentException("Já existem confrontos gerados para esta fase / grupo.");
        }

        List<UUID> distinctIds = request.clubIds().stream().distinct().toList();

        if (distinctIds.size() != request.clubIds().size()) {
            throw new IllegalArgumentException("A lista contém clubes duplicados.");
        }

        List<Club> clubs = clubRepository.findAllById(distinctIds);

        if (clubs.size() != distinctIds.size()) {
            throw new EntityNotFoundException("Um ou mais clubes informados não existem.");
        }

        // Embaralha para que o sorteio da tabela seja aleatório a cada geração
        List<Club> participants = new ArrayList<>(clubs);
        Collections.shuffle(participants);

        initializeStandings(stage, groupName, participants);

        List<Match> generatedMatches = buildMatches(stage, groupName, participants, request.doubleRoundTobin());

        matchRepository.saveAll(generatedMatches);

        return generatedMatches.size();
    }

    private List<Match> buildMatches(Stage stage, String groupName, List<Club> clubs, boolean doubleRoundRobin) {
        List<Club> rotation = new ArrayList<>(clubs);

        if (rotation.size() % 2 != 0) {
            rotation.add(null); // Representa folga (bye) quando o total de clubes é impar
        }

        int numTeams = rotation.size();
        int roundsPerLeg = numTeams - 1;
        int halfSize = numTeams / 2;

        List<Match> firstLeg = new ArrayList<>();
        List<Match> secondLeg = new ArrayList<>();

        for (int round = 0; round < roundsPerLeg; round++) {
            int roundNumber = round + 1;

            for (int i = 0; i < halfSize; i++) {
                Club teamA = rotation.get(i);
                Club teamB = rotation.get(numTeams - 1 - i);

                if (teamA == null || teamB == null) {
                    continue; // Pula confronto de folga
                }

                // Alterna mando de  campo para equilibrar jogos em casa e fora
                boolean swapHomeAway = (i == 0 && round % 2 == 1) || (i > 0 && i % 2 == 1);
                Club home = swapHomeAway ? teamB : teamA;
                Club away = swapHomeAway ? teamA : teamB;

                firstLeg.add(createMatch(stage, groupName, roundNumber, home, away));

                if (doubleRoundRobin) {
                    secondLeg.add(createMatch(stage, groupName, roundNumber + roundsPerLeg, away, home));
                }
            }

            // mantém o indice 0 fixo e rotaciona os demais no sentido horário
            Club last = rotation.remove(numTeams - 1);

            rotation.add(1, last);
        }

        List<Match> allMatches = new ArrayList<>(firstLeg);

        allMatches.addAll(secondLeg);

        return allMatches;
    }

    private Match createMatch(Stage stage, String groupName, int round, Club away, Club home) {
        Match match = new Match();
        match.setStage(stage);
        match.setGroupName(groupName);
        match.setRoundNumber(round);
        match.setHomeClub(home);
        match.setAwayClub(away);
        match.setStatus(MatchStatus.SCHEDULED);
        return match;
    }

    private void initializeStandings(Stage stage, String groupName, List<Club> clubs) {
        List<Club> sortedByName = clubs.stream().sorted(Comparator.comparing(Club::getName)).toList();

        List<Standing> initialRows = new ArrayList<>(sortedByName.size());

        for (int i = 0; i < sortedByName.size(); i++) {
            Standing row = new Standing();
            row.setStage(stage);
            row.setGroupName(groupName);
            row.setClub(sortedByName.get(i));
            row.setPosition(i + 1);
            initialRows.add(row);
        }

        standingRepository.saveAll(initialRows);
    }
}
