package br.com.alura.meetup.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public record EventRequest(
        @NotBlank String titulo,
        @NotBlank String descricao,
        @NotNull @Future LocalDateTime dataHora,
        @NotBlank String local,
        @Positive int capacidade
) {}
