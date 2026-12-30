package com.herval.football.leagues.api.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record GenerateFixtureRequest(
        String groupName, // Optional> null para pontos corridos único: "Grupo A" pra a fase de grupos
        boolean doubleRoundTobin, // true = Turno e returno; false = Turno único (ex: 1ª fase da série C)
        @NotEmpty(message = "A lista de clubes é obrigatória")
        @Size(min = 2, message = "São necessários pelo menos 2 clubes")
        List<UUID> clubIds
) {
}
