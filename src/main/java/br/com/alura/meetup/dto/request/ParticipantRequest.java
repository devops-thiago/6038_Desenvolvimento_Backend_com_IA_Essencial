package br.com.alura.meetup.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ParticipantRequest(
        @NotBlank String nome,
        @NotBlank @Email String email
) {}
