package br.com.alura.meetup.service;

import br.com.alura.meetup.dto.RegistrationRequest;
import br.com.alura.meetup.dto.RegistrationResponse;
import br.com.alura.meetup.repository.EventRepository;
import br.com.alura.meetup.repository.ParticipantRepository;
import br.com.alura.meetup.repository.RegistrationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RegistrationService {

    private final RegistrationRepository repository;
    private final EventRepository eventRepository;
    private final ParticipantRepository participantRepository;

    public RegistrationService(RegistrationRepository repository,
                               EventRepository eventRepository,
                               ParticipantRepository participantRepository) {
        this.repository = repository;
        this.eventRepository = eventRepository;
        this.participantRepository = participantRepository;
    }

    public RegistrationResponse register(Long eventId, RegistrationRequest request) {
        throw new UnsupportedOperationException();
    }

    public List<RegistrationResponse> findAllByEvent(Long eventId) {
        throw new UnsupportedOperationException();
    }

    public void cancel(Long eventId, Long registrationId) {
        throw new UnsupportedOperationException();
    }
}
