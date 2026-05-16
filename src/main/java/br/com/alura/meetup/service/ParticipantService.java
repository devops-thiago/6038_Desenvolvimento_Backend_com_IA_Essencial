package br.com.alura.meetup.service;

import br.com.alura.meetup.dto.ParticipantPatchRequest;
import br.com.alura.meetup.dto.ParticipantRequest;
import br.com.alura.meetup.dto.ParticipantResponse;
import br.com.alura.meetup.repository.ParticipantRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ParticipantService {

    private final ParticipantRepository repository;

    public ParticipantService(ParticipantRepository repository) {
        this.repository = repository;
    }

    public ParticipantResponse create(ParticipantRequest request) {
        throw new UnsupportedOperationException();
    }

    public List<ParticipantResponse> findAll() {
        throw new UnsupportedOperationException();
    }

    public ParticipantResponse findById(Long id) {
        throw new UnsupportedOperationException();
    }

    public ParticipantResponse update(Long id, ParticipantPatchRequest request) {
        throw new UnsupportedOperationException();
    }

    public void delete(Long id) {
        throw new UnsupportedOperationException();
    }
}
