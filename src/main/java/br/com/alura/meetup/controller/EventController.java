package br.com.alura.meetup.controller;

import br.com.alura.meetup.dto.request.EventRequest;
import br.com.alura.meetup.dto.response.EventResponse;
import br.com.alura.meetup.service.EventService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/eventos")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @PostMapping
    public ResponseEntity<EventResponse> criarEvento(@Valid @RequestBody EventRequest request) {
        EventResponse response = eventService.criarEvento(request);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    public ResponseEntity<List<EventResponse>> listarEventos() {
        return ResponseEntity.ok(eventService.listarEventos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(eventService.buscarPorId(id));
    }

    @GetMapping("/busca")
    public ResponseEntity<List<EventResponse>> buscarEventosPorLocal(@RequestParam String local) {
        return ResponseEntity.ok(eventService.buscarEventosPorLocal(local));
    }

    @GetMapping("/proximos")
    public ResponseEntity<List<EventResponse>> listarProximosEventos() {
        return ResponseEntity.ok(eventService.listarProximosEventos());
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventResponse> atualizarEvento(@PathVariable Long id,
                                                          @Valid @RequestBody EventRequest request) {
        return ResponseEntity.ok(eventService.atualizarEvento(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarEvento(@PathVariable Long id) {
        eventService.deletarEvento(id);
        return ResponseEntity.noContent().build();
    }
}
