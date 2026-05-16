package br.com.alura.meetup.dto;

import jakarta.validation.constraints.NotNull;

public record RegistrationRequest(
        @NotNull Long participanteId
) {}
