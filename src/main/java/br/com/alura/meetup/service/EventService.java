package br.com.alura.meetup.service;

import br.com.alura.meetup.dto.request.EventRequest;
import br.com.alura.meetup.dto.response.EventResponse;
import br.com.alura.meetup.entity.Event;
import br.com.alura.meetup.entity.RegistrationStatus;
import br.com.alura.meetup.exception.ResourceNotFoundException;
import br.com.alura.meetup.repository.EventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EventService {

    private static final Logger log = LoggerFactory.getLogger(EventService.class);

    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Transactional
    public EventResponse criarEvento(EventRequest request) {
        log.debug("Iniciando criação de evento: {}", request.titulo());
        if (request.dataHora().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("A data do evento não pode ser no passado");
        }
        Event event = new Event(
                request.titulo(),
                request.descricao(),
                request.dataHora(),
                request.local(),
                request.limiteVagas()
        );
        Event saved = eventRepository.save(event);
        log.info("Evento criado com id={}", saved.getId());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<EventResponse> listarEventos() {
        return eventRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public EventResponse buscarPorId(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Evento não encontrado com id: " + id));
        return toResponse(event);
    }

    @Transactional(readOnly = true)
    public List<EventResponse> buscarEventosPorLocal(String local) {
        return eventRepository.findByLocationContainingIgnoreCase(local).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EventResponse> listarProximosEventos() {
        return eventRepository.findByDateTimeAfterOrderByDateTimeAsc(LocalDateTime.now()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public EventResponse atualizarEvento(Long id, EventRequest request) {
        log.debug("Iniciando atualização do evento id={}", id);
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Evento não encontrado com id: " + id));
        event.setTitle(request.titulo());
        event.setDescription(request.descricao());
        event.setDateTime(request.dataHora());
        event.setLocation(request.local());
        event.setCapacity(request.limiteVagas());
        Event saved = eventRepository.save(event);
        log.info("Evento atualizado com id={}", saved.getId());
        return toResponse(saved);
    }

    @Transactional
    public void deletarEvento(Long id) {
        log.debug("Iniciando exclusão do evento id={}", id);
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Evento não encontrado com id: " + id));
        eventRepository.delete(event);
        log.info("Evento deletado com id={}", id);
    }

    private EventResponse toResponse(Event event) {
        int activeRegistrations = (int) event.getRegistrations().stream()
                .filter(r -> RegistrationStatus.ACTIVE.equals(r.getStatus()))
                .count();
        return new EventResponse(
                event.getId(),
                event.getTitle(),
                event.getDescription(),
                event.getDateTime(),
                event.getLocation(),
                event.getCapacity(),
                event.getCapacity() - activeRegistrations
        );
    }
}
