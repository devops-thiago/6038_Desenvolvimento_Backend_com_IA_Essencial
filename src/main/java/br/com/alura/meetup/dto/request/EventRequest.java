package br.com.alura.meetup.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record EventRequest(
        @NotBlank String titulo,
        String descricao,
        @NotNull @Future LocalDateTime dataHora,
        String local,
        @NotNull @Min(1) Integer limiteVagas
) {}
