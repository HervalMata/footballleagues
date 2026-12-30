package com.herval.football.leagues.api.controler;

import com.herval.football.leagues.api.dto.GenerateFixtureRequest;
import com.herval.football.leagues.service.FixtureGeneratorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/stages")
public class StageAdminController {

    private final FixtureGeneratorService fixtureGeneratorService;

    public StageAdminController(FixtureGeneratorService fixtureGeneratorService) {
        this.fixtureGeneratorService = fixtureGeneratorService;
    }

    @PostMapping("{stageId}/fixtures")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> generateFixtures(
            @PathVariable UUID stageId,
            @Valid @RequestBody GenerateFixtureRequest request
    ) {
        int createdMatches = fixtureGeneratorService.generateRoundRobin(stageId, request);

        return Map.of(
                "stageId", stageId,
                "groupName", request.groupName() != null ? request.groupName() : "UNIQUE",
                "matchesCreated", createdMatches
        );
    }

}
