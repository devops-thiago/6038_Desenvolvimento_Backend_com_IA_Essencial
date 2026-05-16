package br.com.alura.meetup.service;

import br.com.alura.meetup.dto.EventPatchRequest;
import br.com.alura.meetup.dto.EventRequest;
import br.com.alura.meetup.dto.EventResponse;
import br.com.alura.meetup.repository.EventRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EventService {

    private final EventRepository repository;

    public EventService(EventRepository repository) {
        this.repository = repository;
    }

    public EventResponse create(EventRequest request) {
        throw new UnsupportedOperationException();
    }

    public List<EventResponse> findAll() {
        throw new UnsupportedOperationException();
    }

    public EventResponse findById(Long id) {
        throw new UnsupportedOperationException();
    }

    public EventResponse update(Long id, EventPatchRequest request) {
        throw new UnsupportedOperationException();
    }

    public void delete(Long id) {
        throw new UnsupportedOperationException();
    }
}
