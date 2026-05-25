package br.com.alura.meetup.controller;

import br.com.alura.meetup.dto.request.RegistrationRequest;
import br.com.alura.meetup.entity.Event;
import br.com.alura.meetup.entity.Participant;
import br.com.alura.meetup.entity.Registration;
import br.com.alura.meetup.entity.RegistrationStatus;
import br.com.alura.meetup.repository.EventRepository;
import br.com.alura.meetup.repository.ParticipantRepository;
import br.com.alura.meetup.repository.RegistrationRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RegistrationControllerTest {

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;
    private final EventRepository eventRepository;
    private final ParticipantRepository participantRepository;
    private final RegistrationRepository registrationRepository;

    @Autowired
    RegistrationControllerTest(MockMvc mockMvc,
                                ObjectMapper objectMapper,
                                EventRepository eventRepository,
                                ParticipantRepository participantRepository,
                                RegistrationRepository registrationRepository) {
        this.mockMvc = mockMvc;
        this.objectMapper = objectMapper;
        this.eventRepository = eventRepository;
        this.participantRepository = participantRepository;
        this.registrationRepository = registrationRepository;
    }

    // -------------------------------------------------------------------------
    // POST /api/eventos/{eventoId}/inscricoes
    // -------------------------------------------------------------------------

    @Test
    void deveCriarInscricaoComSucesso() throws Exception {
        Event evento = eventRepository.save(criarEvento(100, LocalDateTime.now().plusDays(2)));
        Participant participante = participantRepository.save(new Participant("Ana Silva", "ana@email.com"));

        mockMvc.perform(post("/api/eventos/" + evento.getId() + "/inscricoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RegistrationRequest(participante.getId()))))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.emailParticipante").value("ana@email.com"));
    }

    @Test
    void deveRetornar404QuandoEventoNaoExiste() throws Exception {
        mockMvc.perform(post("/api/eventos/9999/inscricoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RegistrationRequest(1L))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").exists());
    }

    @Test
    void deveRetornar404QuandoParticipanteNaoExiste() throws Exception {
        Event evento = eventRepository.save(criarEvento(100, LocalDateTime.now().plusDays(2)));

        mockMvc.perform(post("/api/eventos/" + evento.getId() + "/inscricoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RegistrationRequest(9999L))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").exists());
    }

    @Test
    void deveRetornar409QuandoEventoLotado() throws Exception {
        Event evento = eventRepository.save(criarEvento(1, LocalDateTime.now().plusDays(2)));
        Participant participanteA = participantRepository.save(new Participant("Ana Silva", "ana@email.com"));
        registrationRepository.save(
                new Registration(evento, participanteA, LocalDateTime.now(), RegistrationStatus.ACTIVE));
        Participant participanteB = participantRepository.save(new Participant("Bob Santos", "bob@email.com"));

        mockMvc.perform(post("/api/eventos/" + evento.getId() + "/inscricoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RegistrationRequest(participanteB.getId()))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").exists());
    }

    @Test
    void deveRetornar409QuandoInscricaoDuplicada() throws Exception {
        Event evento = eventRepository.save(criarEvento(100, LocalDateTime.now().plusDays(2)));
        Participant participante = participantRepository.save(new Participant("Ana Silva", "ana@email.com"));
        registrationRepository.save(
                new Registration(evento, participante, LocalDateTime.now(), RegistrationStatus.ACTIVE));

        mockMvc.perform(post("/api/eventos/" + evento.getId() + "/inscricoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RegistrationRequest(participante.getId()))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").exists());
    }

    @Test
    void deveRetornar422QuandoEventoNoPassado() throws Exception {
        // salvo diretamente via repositório para contornar a validação @Future do EventRequest
        Event eventoPassado = eventRepository.save(
                criarEvento(100, LocalDateTime.now().minusDays(1)));
        Participant participante = participantRepository.save(new Participant("Ana Silva", "ana@email.com"));

        mockMvc.perform(post("/api/eventos/" + eventoPassado.getId() + "/inscricoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RegistrationRequest(participante.getId()))))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.mensagem").exists());
    }

    @Test
    void deveRetornar422QuandoBodyInvalido() throws Exception {
        Event evento = eventRepository.save(criarEvento(100, LocalDateTime.now().plusDays(2)));

        mockMvc.perform(post("/api/eventos/" + evento.getId() + "/inscricoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"participanteId\": null}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.mensagem").exists());
    }

    // -------------------------------------------------------------------------
    // GET /api/eventos/{eventoId}/inscricoes
    // -------------------------------------------------------------------------

    @Test
    void deveListarInscricoesDoEvento() throws Exception {
        Event evento = eventRepository.save(criarEvento(100, LocalDateTime.now().plusDays(2)));
        Participant participante = participantRepository.save(new Participant("Ana Silva", "ana@email.com"));
        registrationRepository.save(
                new Registration(evento, participante, LocalDateTime.now(), RegistrationStatus.ACTIVE));

        mockMvc.perform(get("/api/eventos/" + evento.getId() + "/inscricoes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].emailParticipante").value("ana@email.com"))
                .andExpect(jsonPath("$[0].status").value("ACTIVE"));
    }

    // -------------------------------------------------------------------------
    // PATCH /api/eventos/{eventoId}/inscricoes/{inscricaoId}/cancelar
    // -------------------------------------------------------------------------

    @Test
    void deveCancelarInscricaoComSucesso() throws Exception {
        Event evento = eventRepository.save(criarEvento(100, LocalDateTime.now().plusDays(2)));
        Participant participante = participantRepository.save(new Participant("Ana Silva", "ana@email.com"));
        Registration inscricao = registrationRepository.save(
                new Registration(evento, participante, LocalDateTime.now(), RegistrationStatus.ACTIVE));

        mockMvc.perform(patch("/api/eventos/" + evento.getId() + "/inscricoes/" + inscricao.getId() + "/cancelar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void deveRetornar422QuandoCancelamentoTardio() throws Exception {
        Event evento = eventRepository.save(criarEvento(100, LocalDateTime.now().plusHours(12)));
        Participant participante = participantRepository.save(new Participant("Ana Silva", "ana@email.com"));
        Registration inscricao = registrationRepository.save(
                new Registration(evento, participante, LocalDateTime.now(), RegistrationStatus.ACTIVE));

        mockMvc.perform(patch("/api/eventos/" + evento.getId() + "/inscricoes/" + inscricao.getId() + "/cancelar"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.mensagem").value("Cancelamento permitido somente até 24h antes do evento"));
    }

    @Test
    void deveRetornar404QuandoInscricaoNaoExiste() throws Exception {
        Event evento = eventRepository.save(criarEvento(100, LocalDateTime.now().plusDays(2)));

        mockMvc.perform(patch("/api/eventos/" + evento.getId() + "/inscricoes/9999/cancelar"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").exists());
    }

    @Test
    void deveRetornar422QuandoInscricaoJaCancelada() throws Exception {
        Event evento = eventRepository.save(criarEvento(100, LocalDateTime.now().plusDays(2)));
        Participant participante = participantRepository.save(new Participant("Ana Silva", "ana@email.com"));
        Registration inscricao = registrationRepository.save(
                new Registration(evento, participante, LocalDateTime.now(), RegistrationStatus.CANCELLED));

        mockMvc.perform(patch("/api/eventos/" + evento.getId() + "/inscricoes/" + inscricao.getId() + "/cancelar"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.mensagem").exists());
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private Event criarEvento(int capacidade, LocalDateTime dataHora) {
        return new Event("Java Summit 2026", "Conferência de Java", dataHora, "São Paulo", capacidade);
    }
}
