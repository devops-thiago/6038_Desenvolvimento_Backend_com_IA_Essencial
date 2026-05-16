package br.com.alura.meetup.dto;

public record ParticipantResponse(
        Long id,
        String nome,
        String email
) {}
