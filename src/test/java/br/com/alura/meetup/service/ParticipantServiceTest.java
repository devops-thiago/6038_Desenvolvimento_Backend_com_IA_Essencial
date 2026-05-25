package br.com.alura.meetup.service;

import br.com.alura.meetup.dto.request.ParticipantRequest;
import br.com.alura.meetup.dto.response.ParticipantResponse;
import br.com.alura.meetup.entity.Participant;
import br.com.alura.meetup.exception.ConflictException;
import br.com.alura.meetup.exception.ResourceNotFoundException;
import br.com.alura.meetup.repository.ParticipantRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ParticipantServiceTest {

    @Mock
    private ParticipantRepository participantRepository;

    @InjectMocks
    private ParticipantService participantService;

    // -------------------------------------------------------------------------
    // CADASTRO — SUCESSO
    // -------------------------------------------------------------------------

    @Test
    void deveCadastrarParticipanteComSucesso() {
        // Arrange
        ParticipantRequest request = criarParticipanteRequest();
        Participant participanteSalvo = criarParticipante();

        when(participantRepository.findByEmail("ana@email.com")).thenReturn(Optional.empty());
        when(participantRepository.save(any(Participant.class))).thenReturn(participanteSalvo);

        // Act
        ParticipantResponse response = participantService.cadastrar(request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.nome()).isEqualTo("Ana Silva");
        assertThat(response.email()).isEqualTo("ana@email.com");
        verify(participantRepository).save(any(Participant.class));
    }

    // -------------------------------------------------------------------------
    // CADASTRO — VALIDAÇÕES
    // -------------------------------------------------------------------------

    @Test
    void deveLancarExcecaoQuandoEmailDuplicado() {
        // Arrange
        ParticipantRequest request = criarParticipanteRequest();
        Participant participanteExistente = criarParticipante();

        when(participantRepository.findByEmail("ana@email.com")).thenReturn(Optional.of(participanteExistente));

        // Act + Assert
        assertThatThrownBy(() -> participantService.cadastrar(request))
                .isInstanceOf(ConflictException.class);

        verify(participantRepository, never()).save(any(Participant.class));
    }

    // -------------------------------------------------------------------------
    // ATUALIZAÇÃO — SUCESSO
    // -------------------------------------------------------------------------

    @Test
    void deveAtualizarParticipanteComSucesso() {
        // Arrange
        Participant participanteExistente = criarParticipante();
        ParticipantRequest requestAtualizado = new ParticipantRequest("Ana Silva Atualizada", "ana.nova@email.com");
        Participant participanteAtualizado = new Participant("Ana Silva Atualizada", "ana.nova@email.com");
        setId(participanteAtualizado, 1L);

        when(participantRepository.findById(1L)).thenReturn(Optional.of(participanteExistente));
        when(participantRepository.save(any(Participant.class))).thenReturn(participanteAtualizado);

        // Act
        ParticipantResponse response = participantService.atualizar(1L, requestAtualizado);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.nome()).isEqualTo("Ana Silva Atualizada");
        assertThat(response.email()).isEqualTo("ana.nova@email.com");
        verify(participantRepository).save(any(Participant.class));
    }

    // -------------------------------------------------------------------------
    // ATUALIZAÇÃO — VALIDAÇÕES
    // -------------------------------------------------------------------------

    @Test
    void deveLancarExcecaoQuandoAtualizarParticipanteInexistente() {
        // Arrange
        when(participantRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> participantService.atualizar(99L, criarParticipanteRequest()))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(participantRepository, never()).save(any(Participant.class));
    }

    // -------------------------------------------------------------------------
    // DELEÇÃO — SUCESSO
    // -------------------------------------------------------------------------

    @Test
    void deveDeletarParticipanteComSucesso() {
        // Arrange
        Participant participante = criarParticipante();

        when(participantRepository.findById(1L)).thenReturn(Optional.of(participante));

        // Act + Assert
        org.junit.jupiter.api.Assertions.assertDoesNotThrow(() -> participantService.deletar(1L));

        verify(participantRepository).delete(participante);
    }

    // -------------------------------------------------------------------------
    // DELEÇÃO — VALIDAÇÕES
    // -------------------------------------------------------------------------

    @Test
    void deveLancarExcecaoQuandoDeletarParticipanteInexistente() {
        // Arrange
        when(participantRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> participantService.deletar(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(participantRepository, never()).delete(any(Participant.class));
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private Participant criarParticipante() {
        Participant participante = new Participant("Ana Silva", "ana@email.com");
        setId(participante, 1L);
        return participante;
    }

    private ParticipantRequest criarParticipanteRequest() {
        return new ParticipantRequest("Ana Silva", "ana@email.com");
    }

    private void setId(Participant participante, Long id) {
        try {
            var field = Participant.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(participante, id);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Não foi possível setar o ID do participante no teste", e);
        }
    }
}
