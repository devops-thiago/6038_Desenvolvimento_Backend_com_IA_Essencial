package br.com.alura.meetup.dto;

import java.time.LocalDateTime;

public record EventResponse(
        Long id,
        String titulo,
        String descricao,
        LocalDateTime dataHora,
        String local,
        int capacidade,
        int vagasDisponiveis
) {}
