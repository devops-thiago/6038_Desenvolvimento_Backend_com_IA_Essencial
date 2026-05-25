package br.com.alura.meetup.controller;

import br.com.alura.meetup.dto.request.EventRequest;
import br.com.alura.meetup.entity.Event;
import br.com.alura.meetup.repository.EventRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EventControllerTest {

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;
    private final EventRepository eventRepository;

    @Autowired
    EventControllerTest(MockMvc mockMvc, ObjectMapper objectMapper, EventRepository eventRepository) {
        this.mockMvc = mockMvc;
        this.objectMapper = objectMapper;
        this.eventRepository = eventRepository;
    }

    // -------------------------------------------------------------------------
    // POST /api/eventos
    // -------------------------------------------------------------------------

    @Test
    void deveCriarEventoComSucesso() throws Exception {
        mockMvc.perform(post("/api/eventos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(criarEventoRequest())))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.titulo").value("Java Summit 2026"))
                .andExpect(jsonPath("$.limiteVagas").value(100));
    }

    @Test
    void deveRetornar422QuandoDataNoPassado() throws Exception {
        EventRequest request = new EventRequest(
                "Java Summit 2026", "Conferência de Java",
                LocalDateTime.now().minusDays(1), "São Paulo", 100);

        mockMvc.perform(post("/api/eventos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.mensagem").exists());
    }

    @Test
    void deveRetornar422QuandoBodyInvalido() throws Exception {
        EventRequest request = new EventRequest(
                "", "Descrição", LocalDateTime.now().plusMonths(1), "São Paulo", 100);

        mockMvc.perform(post("/api/eventos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.mensagem").exists());
    }

    // -------------------------------------------------------------------------
    // GET /api/eventos
    // -------------------------------------------------------------------------

    @Test
    void deveListarTodosEventos() throws Exception {
        eventRepository.save(criarEvento());

        mockMvc.perform(get("/api/eventos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].titulo").value("Java Summit 2026"));
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoHaEventos() throws Exception {
        mockMvc.perform(get("/api/eventos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // -------------------------------------------------------------------------
    // GET /api/eventos/proximos
    // -------------------------------------------------------------------------

    @Test
    void deveListarProximosEventos() throws Exception {
        eventRepository.saveAll(List.of(
                criarEvento(),
                new Event("Passado", "desc", LocalDateTime.now().minusDays(1), "SP", 10)
        ));

        mockMvc.perform(get("/api/eventos/proximos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].titulo").value("Java Summit 2026"));
    }

    // -------------------------------------------------------------------------
    // GET /api/eventos/{id}
    // -------------------------------------------------------------------------

    @Test
    void deveBuscarEventoPorIdComSucesso() throws Exception {
        Event evento = eventRepository.save(criarEvento());

        mockMvc.perform(get("/api/eventos/" + evento.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(evento.getId()))
                .andExpect(jsonPath("$.titulo").value("Java Summit 2026"));
    }

    @Test
    void deveRetornar404QuandoEventoNaoExiste() throws Exception {
        mockMvc.perform(get("/api/eventos/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").exists());
    }

    // -------------------------------------------------------------------------
    // PUT /api/eventos/{id}
    // -------------------------------------------------------------------------

    @Test
    void deveAtualizarEventoComSucesso() throws Exception {
        Event evento = eventRepository.save(criarEvento());
        EventRequest requestAtualizado = new EventRequest(
                "Java Summit 2027", "Conferência atualizada",
                LocalDateTime.now().plusMonths(2), "Rio de Janeiro", 200);

        mockMvc.perform(put("/api/eventos/" + evento.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestAtualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Java Summit 2027"))
                .andExpect(jsonPath("$.local").value("Rio de Janeiro"))
                .andExpect(jsonPath("$.limiteVagas").value(200));
    }

    @Test
    void deveRetornar404AoAtualizarEventoInexistente() throws Exception {
        mockMvc.perform(put("/api/eventos/9999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(criarEventoRequest())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").exists());
    }

    // -------------------------------------------------------------------------
    // DELETE /api/eventos/{id}
    // -------------------------------------------------------------------------

    @Test
    void deveDeletarEventoComSucesso() throws Exception {
        Event evento = eventRepository.save(criarEvento());

        mockMvc.perform(delete("/api/eventos/" + evento.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void deveRetornar404AoDeletarEventoInexistente() throws Exception {
        mockMvc.perform(delete("/api/eventos/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").exists());
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private Event criarEvento() {
        return new Event("Java Summit 2026", "Conferência de Java",
                LocalDateTime.now().plusMonths(1), "São Paulo", 100);
    }

    private EventRequest criarEventoRequest() {
        return new EventRequest("Java Summit 2026", "Conferência de Java",
                LocalDateTime.now().plusMonths(1), "São Paulo", 100);
    }
}
