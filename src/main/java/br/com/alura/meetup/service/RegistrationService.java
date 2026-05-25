package br.com.alura.meetup.service;

import br.com.alura.meetup.dto.request.RegistrationRequest;
import br.com.alura.meetup.dto.response.RegistrationResponse;
import br.com.alura.meetup.entity.Event;
import br.com.alura.meetup.entity.Participant;
import br.com.alura.meetup.entity.Registration;
import br.com.alura.meetup.entity.RegistrationStatus;
import br.com.alura.meetup.exception.ConflictException;
import br.com.alura.meetup.exception.ResourceNotFoundException;
import br.com.alura.meetup.repository.EventRepository;
import br.com.alura.meetup.repository.ParticipantRepository;
import br.com.alura.meetup.repository.RegistrationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class RegistrationService {

    private static final Logger log = LoggerFactory.getLogger(RegistrationService.class);

    private final RegistrationRepository registrationRepository;
    private final EventRepository eventRepository;
    private final ParticipantRepository participantRepository;

    public RegistrationService(RegistrationRepository registrationRepository,
                               EventRepository eventRepository,
                               ParticipantRepository participantRepository) {
        this.registrationRepository = registrationRepository;
        this.eventRepository = eventRepository;
        this.participantRepository = participantRepository;
    }

    @Transactional
    public RegistrationResponse inscrever(Long eventoId, RegistrationRequest request) {
        log.debug("Iniciando inscrição no evento id={} para participante id={}", eventoId, request.participanteId());
        Event event = eventRepository.findById(eventoId)
                .orElseThrow(() -> new ResourceNotFoundException("Evento não encontrado: " + eventoId));

        if (event.getDateTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Não é possível se inscrever em um evento que já ocorreu");
        }

        Participant participant = participantRepository.findById(request.participanteId())
                .orElseThrow(() -> new ResourceNotFoundException("Participante não encontrado: " + request.participanteId()));

        if (registrationRepository.existsByEventAndParticipantAndStatus(event, participant, RegistrationStatus.ACTIVE)) {
            throw new ConflictException("Participante já inscrito neste evento");
        }

        long inscritosAtivos = registrationRepository.countByEventAndStatus(event, RegistrationStatus.ACTIVE);
        if (inscritosAtivos >= event.getCapacity()) {
            throw new ConflictException("Evento sem vagas disponíveis");
        }

        Registration registration = new Registration(event, participant, LocalDateTime.now(), RegistrationStatus.ACTIVE);
        Registration saved = registrationRepository.save(registration);
        log.info("Inscrição realizada com id={}", saved.getId());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<RegistrationResponse> listarInscricoes(Long eventoId) {
        return registrationRepository.findByEventId(eventoId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public RegistrationResponse cancelarInscricao(Long eventoId, Long inscricaoId) {
        log.debug("Iniciando cancelamento da inscrição id={}", inscricaoId);
        Registration registration = registrationRepository.findById(inscricaoId)
                .orElseThrow(() -> new ResourceNotFoundException("Inscrição não encontrada: " + inscricaoId));

        if (registration.getStatus() == RegistrationStatus.CANCELLED) {
            throw new IllegalArgumentException("Inscrição já está cancelada");
        }

        LocalDateTime eventDateTime = registration.getEvent().getDateTime();
        long horasAteEvento = Duration.between(LocalDateTime.now(), eventDateTime).toHours();
        if (horasAteEvento < 24) {
            throw new IllegalArgumentException("Cancelamento permitido somente até 24h antes do evento");
        }

        registration.setStatus(RegistrationStatus.CANCELLED);
        Registration saved = registrationRepository.save(registration);
        log.info("Inscrição cancelada com id={}", saved.getId());
        return toResponse(saved);
    }

    private RegistrationResponse toResponse(Registration registration) {
        return new RegistrationResponse(
                registration.getId(),
                registration.getEvent().getId(),
                registration.getParticipant().getName(),
                registration.getParticipant().getEmail(),
                registration.getRegisteredAt(),
                registration.getStatus().name()
        );
    }
}
