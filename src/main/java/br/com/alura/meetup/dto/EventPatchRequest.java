package br.com.alura.meetup.dto;

import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public record EventPatchRequest(
        String titulo,
        String descricao,
        LocalDateTime dataHora,
        String local,
        @Positive Integer capacidade
) {}
