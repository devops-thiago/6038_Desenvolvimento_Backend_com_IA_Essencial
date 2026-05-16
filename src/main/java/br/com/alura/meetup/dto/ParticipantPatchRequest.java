package br.com.alura.meetup.dto;

import jakarta.validation.constraints.Email;

public record ParticipantPatchRequest(
        String nome,
        @Email String email
) {}
