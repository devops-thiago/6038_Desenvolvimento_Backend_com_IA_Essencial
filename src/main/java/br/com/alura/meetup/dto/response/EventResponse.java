package br.com.alura.meetup.dto.response;

import java.time.LocalDateTime;

public record EventResponse(
        Long id,
        String titulo,
        String descricao,
        LocalDateTime dataHora,
        String local,
        Integer limiteVagas,
        Integer vagasRestantes
) {}
