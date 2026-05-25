package br.com.alura.meetup.dto.request;

import jakarta.validation.constraints.NotNull;

public record RegistrationRequest(
        @NotNull Long participanteId
) {}
