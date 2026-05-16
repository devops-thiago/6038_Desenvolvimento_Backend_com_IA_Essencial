package br.com.alura.meetup.controller;

import br.com.alura.meetup.dto.RegistrationRequest;
import br.com.alura.meetup.dto.RegistrationResponse;
import br.com.alura.meetup.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping(value = "/events/{eventId}/registrations", produces = MediaType.APPLICATION_JSON_VALUE)
public class RegistrationController {

    private final RegistrationService service;

    public RegistrationController(RegistrationService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<RegistrationResponse> register(@PathVariable Long eventId,
                                                         @RequestBody @Valid RegistrationRequest request,
                                                         UriComponentsBuilder uriBuilder) {
        RegistrationResponse response = service.register(eventId, request);
        var uri = uriBuilder.path("/events/{eventId}/registrations/{id}")
                .buildAndExpand(eventId, response.id())
                .toUri();
        return ResponseEntity.created(uri).body(response);
    }

    @GetMapping
    public ResponseEntity<List<RegistrationResponse>> findAllByEvent(@PathVariable Long eventId) {
        return ResponseEntity.ok(service.findAllByEvent(eventId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancel(@PathVariable Long eventId,
                                       @PathVariable Long id) {
        service.cancel(eventId, id);
        return ResponseEntity.noContent().build();
    }
}
