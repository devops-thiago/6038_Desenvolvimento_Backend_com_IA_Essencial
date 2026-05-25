package br.com.alura.meetup.repository;

import br.com.alura.meetup.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findByDateTimeAfterOrderByDateTimeAsc(LocalDateTime dateTime);

    List<Event> findByLocationContainingIgnoreCase(String location);
}
