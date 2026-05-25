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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
class RegistrationServiceTest {

    @Mock
    private RegistrationRepository registrationRepository;

    @Mock
    private EventRepository eventRepository;

    @Mock
    private ParticipantRepository participantRepository;

    @InjectMocks
    private RegistrationService registrationService;

    // -------------------------------------------------------------------------
    // INSCRIÇÃO — SUCESSO
    // -------------------------------------------------------------------------

    @Test
    void deveCriarInscricaoComSucesso() {
        // Arrange
        LocalDateTime dataFutura = LocalDateTime.now().plusDays(2);
        Event evento = criarEvento(100, dataFutura);
        Participant participante = criarParticipante();
        RegistrationRequest request = criarInscricaoRequest();
        Registration inscricaoSalva = criarInscricao(evento, participante, RegistrationStatus.ACTIVE);

        when(eventRepository.findById(1L)).thenReturn(Optional.of(evento));
        when(participantRepository.findById(1L)).thenReturn(Optional.of(participante));
        when(registrationRepository.existsByEventAndParticipantAndStatus(
                evento, participante, RegistrationStatus.ACTIVE)).thenReturn(false);
        when(registrationRepository.countByEventAndStatus(evento, RegistrationStatus.ACTIVE)).thenReturn(0L);
        when(registrationRepository.save(any(Registration.class))).thenReturn(inscricaoSalva);

        // Act
        RegistrationResponse response = registrationService.inscrever(1L, request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.status()).isEqualTo("ACTIVE");
        assertThat(response.emailParticipante()).isEqualTo("ana@email.com");
        assertThat(response.nomeParticipante()).isEqualTo("Ana Silva");
        verify(registrationRepository).save(any(Registration.class));
    }

    // -------------------------------------------------------------------------
    // INSCRIÇÃO — VALIDAÇÕES
    // -------------------------------------------------------------------------

    @Test
    void deveLancarExcecaoQuandoEventoNaoExiste() {
        // Arrange
        when(eventRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> registrationService.inscrever(99L, criarInscricaoRequest()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deveLancarExcecaoQuandoParticipanteNaoExiste() {
        // Arrange
        LocalDateTime dataFutura = LocalDateTime.now().plusDays(2);
        Event evento = criarEvento(100, dataFutura);

        when(eventRepository.findById(1L)).thenReturn(Optional.of(evento));
        when(participantRepository.findById(1L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> registrationService.inscrever(1L, criarInscricaoRequest()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deveLancarExcecaoQuandoEventoLotado() {
        // Arrange
        LocalDateTime dataFutura = LocalDateTime.now().plusDays(2);
        Event evento = criarEvento(50, dataFutura);
        Participant participante = criarParticipante();
        RegistrationRequest request = criarInscricaoRequest();

        when(eventRepository.findById(1L)).thenReturn(Optional.of(evento));
        when(participantRepository.findById(1L)).thenReturn(Optional.of(participante));
        when(registrationRepository.existsByEventAndParticipantAndStatus(
                evento, participante, RegistrationStatus.ACTIVE)).thenReturn(false);
        when(registrationRepository.countByEventAndStatus(evento, RegistrationStatus.ACTIVE)).thenReturn(50L);

        // Act + Assert
        assertThatThrownBy(() -> registrationService.inscrever(1L, request))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void deveLancarExcecaoQuandoInscricaoDuplicada() {
        // Arrange
        LocalDateTime dataFutura = LocalDateTime.now().plusDays(2);
        Event evento = criarEvento(100, dataFutura);
        Participant participante = criarParticipante();
        RegistrationRequest request = criarInscricaoRequest();

        when(eventRepository.findById(1L)).thenReturn(Optional.of(evento));
        when(participantRepository.findById(1L)).thenReturn(Optional.of(participante));
        when(registrationRepository.existsByEventAndParticipantAndStatus(
                evento, participante, RegistrationStatus.ACTIVE)).thenReturn(true);

        // Act + Assert
        assertThatThrownBy(() -> registrationService.inscrever(1L, request))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void deveLancarExcecaoQuandoEventoNoPassado() {
        // Arrange
        LocalDateTime dataPassada = LocalDateTime.now().minusDays(1);
        Event evento = criarEvento(100, dataPassada);

        when(eventRepository.findById(1L)).thenReturn(Optional.of(evento));

        // Act + Assert
        assertThatThrownBy(() -> registrationService.inscrever(1L, criarInscricaoRequest()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // -------------------------------------------------------------------------
    // LISTAGEM
    // -------------------------------------------------------------------------

    @Test
    void deveListarInscricoesDoEvento() {
        // Arrange
        LocalDateTime dataFutura = LocalDateTime.now().plusDays(2);
        Event evento = criarEvento(100, dataFutura);
        Participant participante = criarParticipante();
        Registration inscricao = criarInscricao(evento, participante, RegistrationStatus.ACTIVE);

        when(registrationRepository.findByEventId(1L)).thenReturn(List.of(inscricao));

        // Act
        List<RegistrationResponse> responses = registrationService.listarInscricoes(1L);

        // Assert
        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).emailParticipante()).isEqualTo("ana@email.com");
        assertThat(responses.get(0).status()).isEqualTo("ACTIVE");
    }

    // -------------------------------------------------------------------------
    // CANCELAMENTO — SUCESSO
    // -------------------------------------------------------------------------

    @Test
    void deveCancelarInscricaoComSucesso() {
        // Arrange
        LocalDateTime dataFutura = LocalDateTime.now().plusDays(2);
        Event evento = criarEvento(100, dataFutura);
        Participant participante = criarParticipante();
        Registration inscricao = criarInscricao(evento, participante, RegistrationStatus.ACTIVE);
        Registration inscricaoCancelada = criarInscricao(evento, participante, RegistrationStatus.CANCELLED);

        when(registrationRepository.findById(1L)).thenReturn(Optional.of(inscricao));
        when(registrationRepository.save(any(Registration.class))).thenReturn(inscricaoCancelada);

        // Act
        RegistrationResponse response = registrationService.cancelarInscricao(1L, 1L);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.status()).isEqualTo("CANCELLED");
        verify(registrationRepository).save(inscricao);
    }

    // -------------------------------------------------------------------------
    // CANCELAMENTO — VALIDAÇÕES
    // -------------------------------------------------------------------------

    @Test
    void deveLancarExcecaoQuandoCancelamentoTardio() {
        // Arrange
        LocalDateTime dentroDePouco = LocalDateTime.now().plusHours(12);
        Event evento = criarEvento(100, dentroDePouco);
        Participant participante = criarParticipante();
        Registration inscricao = criarInscricao(evento, participante, RegistrationStatus.ACTIVE);

        when(registrationRepository.findById(1L)).thenReturn(Optional.of(inscricao));

        // Act + Assert
        assertThatThrownBy(() -> registrationService.cancelarInscricao(1L, 1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Cancelamento permitido somente até 24h antes do evento");
    }

    @Test
    void deveLancarExcecaoQuandoInscricaoNaoExiste() {
        // Arrange
        when(registrationRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> registrationService.cancelarInscricao(1L, 99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deveLancarExcecaoQuandoInscricaoJaCancelada() {
        // Arrange
        LocalDateTime dataFutura = LocalDateTime.now().plusDays(2);
        Event evento = criarEvento(100, dataFutura);
        Participant participante = criarParticipante();
        Registration inscricaoCancelada = criarInscricao(evento, participante, RegistrationStatus.CANCELLED);

        when(registrationRepository.findById(1L)).thenReturn(Optional.of(inscricaoCancelada));

        // Act + Assert
        assertThatThrownBy(() -> registrationService.cancelarInscricao(1L, 1L))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private Event criarEvento(int limiteVagas, LocalDateTime dataHora) {
        Event evento = new Event("Java Summit 2026", "Conferência de Java", dataHora, "São Paulo", limiteVagas);
        try {
            var field = Event.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(evento, 1L);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Não foi possível setar o ID do evento no teste", e);
        }
        return evento;
    }

    private Participant criarParticipante() {
        Participant participante = new Participant("Ana Silva", "ana@email.com");
        try {
            var field = Participant.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(participante, 1L);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Não foi possível setar o ID do participante no teste", e);
        }
        return participante;
    }

    private Registration criarInscricao(Event evento, Participant participante, RegistrationStatus status) {
        Registration inscricao = new Registration(evento, participante, LocalDateTime.now(), status);
        try {
            var field = Registration.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(inscricao, 1L);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Não foi possível setar o ID da inscrição no teste", e);
        }
        return inscricao;
    }

    private RegistrationRequest criarInscricaoRequest() {
        return new RegistrationRequest(1L);
    }
}
