package br.com.alura.meetup.service;

import br.com.alura.meetup.dto.request.ParticipantRequest;
import br.com.alura.meetup.dto.response.ParticipantResponse;
import br.com.alura.meetup.entity.Participant;
import br.com.alura.meetup.exception.ConflictException;
import br.com.alura.meetup.exception.ResourceNotFoundException;
import br.com.alura.meetup.repository.ParticipantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ParticipantService {

    private final ParticipantRepository participantRepository;

    public ParticipantService(ParticipantRepository participantRepository) {
        this.participantRepository = participantRepository;
    }

    @Transactional
    public ParticipantResponse cadastrar(ParticipantRequest request) {
        participantRepository.findByEmail(request.email()).ifPresent(p -> {
            throw new ConflictException("Já existe um participante com o e-mail: " + request.email());
        });

        Participant participant = new Participant(request.nome(), request.email());
        Participant saved = participantRepository.save(participant);
        return toResponse(saved);
    }

    @Transactional
    public ParticipantResponse atualizar(Long id, ParticipantRequest request) {
        Participant participant = participantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Participante não encontrado com id: " + id));

        participant.setName(request.nome());
        participant.setEmail(request.email());

        Participant saved = participantRepository.save(participant);
        return toResponse(saved);
    }

    @Transactional
    public void deletar(Long id) {
        Participant participant = participantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Participante não encontrado com id: " + id));

        participantRepository.delete(participant);
    }

    private ParticipantResponse toResponse(Participant participant) {
        return new ParticipantResponse(participant.getId(), participant.getName(), participant.getEmail(), null);
    }
}
