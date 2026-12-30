package com.herval.football.leagues.api.controler;

import com.herval.football.leagues.api.dto.MatchResponse;
import com.herval.football.leagues.api.dto.UpdateScoreRequest;
import com.herval.football.leagues.service.MatchScoreService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/matches")
public class MatchAdminController {

    private final MatchScoreService matchScoreService;

    public MatchAdminController(MatchScoreService matchScoreService) {
        this.matchScoreService = matchScoreService;
    }

    @PatchMapping("/{matchId}/score")
    public MatchResponse updateMatchScore(@PathVariable UUID matchId, @Valid @RequestBody UpdateScoreRequest request) {
        return matchScoreService.updateScore(matchId, request);
    }
}
