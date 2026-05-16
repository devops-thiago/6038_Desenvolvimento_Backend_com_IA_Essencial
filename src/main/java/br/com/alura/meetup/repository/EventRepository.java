package br.com.alura.meetup.repository;

import br.com.alura.meetup.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<Event, Long> {
}
