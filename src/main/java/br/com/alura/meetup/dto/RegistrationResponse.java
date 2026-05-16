package br.com.alura.meetup.dto;

import java.time.LocalDateTime;

public record RegistrationResponse(
        Long id,
        LocalDateTime inscritoEm,
        Long eventoId,
        String eventoTitulo,
        Long participanteId,
        String nomeParticipante
) {}
