package br.com.alura.meetup.controller;

import br.com.alura.meetup.dto.request.ParticipantRequest;
import br.com.alura.meetup.entity.Participant;
import br.com.alura.meetup.repository.ParticipantRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ParticipantControllerTest {

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;
    private final ParticipantRepository participantRepository;

    @Autowired
    ParticipantControllerTest(MockMvc mockMvc, ObjectMapper objectMapper,
                               ParticipantRepository participantRepository) {
        this.mockMvc = mockMvc;
        this.objectMapper = objectMapper;
        this.participantRepository = participantRepository;
    }

    // -------------------------------------------------------------------------
    // POST /api/participantes
    // -------------------------------------------------------------------------

    @Test
    void deveCadastrarParticipanteComSucesso() throws Exception {
        mockMvc.perform(post("/api/participantes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ParticipantRequest("Ana Silva", "ana@email.com"))))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nome").value("Ana Silva"))
                .andExpect(jsonPath("$.email").value("ana@email.com"));
    }

    @Test
    void deveRetornar409QuandoEmailDuplicado() throws Exception {
        participantRepository.save(new Participant("Ana Silva", "ana@email.com"));

        mockMvc.perform(post("/api/participantes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ParticipantRequest("Ana Silva", "ana@email.com"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").exists());
    }

    @Test
    void deveRetornar422QuandoBodyInvalido() throws Exception {
        mockMvc.perform(post("/api/participantes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ParticipantRequest("Ana Silva", "email-invalido"))))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.mensagem").exists());
    }

    // -------------------------------------------------------------------------
    // PUT /api/participantes/{id}
    // -------------------------------------------------------------------------

    @Test
    void deveAtualizarParticipanteComSucesso() throws Exception {
        Participant participante = participantRepository.save(
                new Participant("Ana Silva", "ana@email.com"));

        mockMvc.perform(put("/api/participantes/" + participante.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ParticipantRequest("Ana Silva Atualizada", "ana.nova@email.com"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(participante.getId()))
                .andExpect(jsonPath("$.nome").value("Ana Silva Atualizada"))
                .andExpect(jsonPath("$.email").value("ana.nova@email.com"));
    }

    @Test
    void deveRetornar404AoAtualizarParticipanteInexistente() throws Exception {
        mockMvc.perform(put("/api/participantes/9999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ParticipantRequest("Ana Silva", "ana@email.com"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").exists());
    }

    // -------------------------------------------------------------------------
    // DELETE /api/participantes/{id}
    // -------------------------------------------------------------------------

    @Test
    void deveDeletarParticipanteComSucesso() throws Exception {
        Participant participante = participantRepository.save(
                new Participant("Ana Silva", "ana@email.com"));

        mockMvc.perform(delete("/api/participantes/" + participante.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void deveRetornar404AoDeletarParticipanteInexistente() throws Exception {
        mockMvc.perform(delete("/api/participantes/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").exists());
    }
}
