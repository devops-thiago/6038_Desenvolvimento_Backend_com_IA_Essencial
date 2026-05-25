package br.com.alura.meetup.controller;

import br.com.alura.meetup.dto.request.RegistrationRequest;
import br.com.alura.meetup.dto.response.RegistrationResponse;
import br.com.alura.meetup.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/eventos/{eventoId}/inscricoes")
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping
    public ResponseEntity<RegistrationResponse> inscrever(@PathVariable Long eventoId,
                                                           @Valid @RequestBody RegistrationRequest request) {
        RegistrationResponse response = registrationService.inscrever(eventoId, request);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    public ResponseEntity<List<RegistrationResponse>> listarInscricoes(@PathVariable Long eventoId) {
        return ResponseEntity.ok(registrationService.listarInscricoes(eventoId));
    }

    @PatchMapping("/{inscricaoId}/cancelar")
    public ResponseEntity<RegistrationResponse> cancelarInscricao(@PathVariable Long eventoId,
                                                                    @PathVariable Long inscricaoId) {
        return ResponseEntity.ok(registrationService.cancelarInscricao(eventoId, inscricaoId));
    }
}
