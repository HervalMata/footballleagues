package com.herval.football.leagues.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record UpdateScoreRequest(
        @NotNull(message = "O placar do mandante é obrigatório")
        @Min(value = 0, message = "O placar não pode ser negativo")
        Integer homeScore,
        @NotNull(message = "O placar do visitante é obrigatório")
        @Min(value = 0, message = "O placar não pode ser negativo")
        Integer awayScore,
        @NotNull(message = "A versão da partida é obrigatória para controle de concorrencia")
        Long version
) {
}
