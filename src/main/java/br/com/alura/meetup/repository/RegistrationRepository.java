package br.com.alura.meetup.repository;

import br.com.alura.meetup.entity.Event;
import br.com.alura.meetup.entity.Participant;
import br.com.alura.meetup.entity.Registration;
import br.com.alura.meetup.entity.RegistrationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {

    boolean existsByEventAndParticipantAndStatus(Event event, Participant participant, RegistrationStatus status);

    long countByEventAndStatus(Event event, RegistrationStatus status);

    List<Registration> findByEventId(Long eventId);
}
