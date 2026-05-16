package br.com.alura.meetup.repository;

import br.com.alura.meetup.entity.Registration;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {

    List<Registration> findByEventId(Long eventId);

    boolean existsByEventIdAndParticipantId(Long eventId, Long participantId);
}
