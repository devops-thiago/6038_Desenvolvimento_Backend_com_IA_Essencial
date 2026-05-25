package br.com.alura.meetup.service;

import br.com.alura.meetup.dto.request.EventRequest;
import br.com.alura.meetup.dto.response.EventResponse;
import br.com.alura.meetup.entity.Event;
import br.com.alura.meetup.exception.ResourceNotFoundException;
import br.com.alura.meetup.repository.EventRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @InjectMocks
    private EventService eventService;

    // -------------------------------------------------------------------------
    // CRIAÇÃO
    // -------------------------------------------------------------------------

    @Test
    void deveCriarEventoComSucesso() {
        // Arrange
        EventRequest request = criarEventoRequest();
        Event eventoSalvo = criarEvento();
        when(eventRepository.save(any(Event.class))).thenReturn(eventoSalvo);

        // Act
        EventResponse response = eventService.criarEvento(request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.titulo()).isEqualTo("Java Summit 2026");
        assertThat(response.descricao()).isEqualTo("Conferência de Java");
        assertThat(response.local()).isEqualTo("São Paulo");
        assertThat(response.limiteVagas()).isEqualTo(100);
        verify(eventRepository).save(any(Event.class));
    }

    @Test
    void deveLancarExcecaoQuandoDataNoPassado() {
        // Arrange
        EventRequest request = new EventRequest(
                "Java Summit 2026",
                "Conferência de Java",
                LocalDateTime.now().minusDays(1),
                "São Paulo",
                100
        );

        // Act + Assert
        assertThatThrownBy(() -> eventService.criarEvento(request))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // -------------------------------------------------------------------------
    // BUSCA
    // -------------------------------------------------------------------------

    @Test
    void deveBuscarEventoPorIdComSucesso() {
        // Arrange
        Event evento = criarEvento();
        when(eventRepository.findById(1L)).thenReturn(Optional.of(evento));

        // Act
        EventResponse response = eventService.buscarPorId(1L);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.titulo()).isEqualTo("Java Summit 2026");
    }

    @Test
    void deveLancarExcecaoQuandoEventoNaoExiste() {
        // Arrange
        when(eventRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> eventService.buscarPorId(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // -------------------------------------------------------------------------
    // BUSCA POR LOCAL
    // -------------------------------------------------------------------------

    @Test
    void deveBuscarEventosPorLocal() {
        // Arrange
        Event evento = criarEvento();
        when(eventRepository.findByLocationContainingIgnoreCase("paulo"))
                .thenReturn(List.of(evento));

        // Act
        List<EventResponse> responses = eventService.buscarEventosPorLocal("paulo");

        // Assert
        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).local()).isEqualTo("São Paulo");
        verify(eventRepository).findByLocationContainingIgnoreCase("paulo");
    }

    @Test
    void deveRetornarListaVaziaQuandoLocalNaoEncontrado() {
        // Arrange
        when(eventRepository.findByLocationContainingIgnoreCase("Curitiba"))
                .thenReturn(List.of());

        // Act
        List<EventResponse> responses = eventService.buscarEventosPorLocal("Curitiba");

        // Assert
        assertThat(responses).isEmpty();
        verify(eventRepository).findByLocationContainingIgnoreCase("Curitiba");
    }

    // -------------------------------------------------------------------------
    // LISTAGEM
    // -------------------------------------------------------------------------

    @Test
    void deveListarTodosEventos() {
        // Arrange
        List<Event> eventos = List.of(criarEvento());
        when(eventRepository.findAll()).thenReturn(eventos);

        // Act
        List<EventResponse> responses = eventService.listarEventos();

        // Assert
        assertThat(responses).isNotNull();
        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).titulo()).isEqualTo("Java Summit 2026");
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoHaEventos() {
        // Arrange
        when(eventRepository.findAll()).thenReturn(List.of());

        // Act
        List<EventResponse> responses = eventService.listarEventos();

        // Assert
        assertThat(responses).isNotNull();
        assertThat(responses).isEmpty();
    }

    @Test
    void deveListarApenasEventosFuturos() {
        // Arrange
        List<Event> eventosFuturos = List.of(criarEvento());
        when(eventRepository.findByDateTimeAfterOrderByDateTimeAsc(any(LocalDateTime.class)))
                .thenReturn(eventosFuturos);

        LocalDateTime antes = LocalDateTime.now();

        // Act
        List<EventResponse> responses = eventService.listarProximosEventos();

        // Assert
        ArgumentCaptor<LocalDateTime> captor = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(eventRepository).findByDateTimeAfterOrderByDateTimeAsc(captor.capture());

        LocalDateTime dataPassada = captor.getValue();
        assertThat(dataPassada).isAfterOrEqualTo(antes);
        assertThat(responses).hasSize(1);
    }

    // -------------------------------------------------------------------------
    // ATUALIZAÇÃO
    // -------------------------------------------------------------------------

    @Test
    void deveAtualizarEventoComSucesso() {
        // Arrange
        Event eventoExistente = criarEvento();
        EventRequest request = criarEventoRequest();
        Event eventoAtualizado = criarEvento();
        when(eventRepository.findById(1L)).thenReturn(Optional.of(eventoExistente));
        when(eventRepository.save(any(Event.class))).thenReturn(eventoAtualizado);

        // Act
        EventResponse response = eventService.atualizarEvento(1L, request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(1L);
        verify(eventRepository).save(any(Event.class));
    }

    @Test
    void deveLancarExcecaoAoAtualizarEventoInexistente() {
        // Arrange
        when(eventRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> eventService.atualizarEvento(99L, criarEventoRequest()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // -------------------------------------------------------------------------
    // DELEÇÃO
    // -------------------------------------------------------------------------

    @Test
    void deveDeletarEventoComSucesso() {
        // Arrange
        Event evento = criarEvento();
        when(eventRepository.findById(1L)).thenReturn(Optional.of(evento));

        // Act
        eventService.deletarEvento(1L);

        // Assert
        verify(eventRepository).delete(evento);
    }

    @Test
    void deveLancarExcecaoAoDeletarEventoInexistente() {
        // Arrange
        when(eventRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> eventService.deletarEvento(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private Event criarEvento() {
        LocalDateTime dataFutura = LocalDateTime.now().plusMonths(1);
        Event evento = new Event("Java Summit 2026", "Conferência de Java", dataFutura, "São Paulo", 100);
        // simula ID gerado pelo banco via reflexão
        try {
            var field = Event.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(evento, 1L);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Não foi possível setar o ID do evento no teste", e);
        }
        return evento;
    }

    private EventRequest criarEventoRequest() {
        return new EventRequest(
                "Java Summit 2026",
                "Conferência de Java",
                LocalDateTime.now().plusMonths(1),
                "São Paulo",
                100
        );
    }
}
