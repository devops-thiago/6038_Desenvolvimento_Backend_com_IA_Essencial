package br.com.alura.meetup.dto.response;

import java.time.LocalDateTime;

public record RegistrationResponse(
        Long id,
        Long eventoId,
        String nomeParticipante,
        String emailParticipante,
        LocalDateTime dataInscricao,
        String status
) {}
