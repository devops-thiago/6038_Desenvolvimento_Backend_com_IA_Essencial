package br.com.alura.meetup.dto.response;

import java.time.LocalDateTime;

public record ParticipantResponse(
        Long id,
        String nome,
        String email,
        LocalDateTime criadoEm
) {}
