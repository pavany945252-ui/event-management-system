package com.example.events.repository;

import com.example.events.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findAllByOrderByEventDateAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Event> findWithLockingById(Long id);
}
