package com.example.events.service;

import com.example.events.model.Event;
import com.example.events.model.User;
import com.example.events.repository.EventRepository;
import com.example.events.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class EventService {

    private final EventRepository events;
    private final UserRepository users;

    public EventService(EventRepository events, UserRepository users) {
        this.events = events;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public List<Event> listAll() {
        return events.findAllByOrderByEventDateAsc();
    }

    @Transactional(readOnly = true)
    public Set<Long> bookedEventIds(String email) {
        User user = users.findByEmail(email.toLowerCase(Locale.ROOT)).orElseThrow();
        return events.findAll().stream()
                .filter(e -> e.getAttendees().contains(user))
                .map(Event::getId)
                .collect(Collectors.toSet());
    }

    @Transactional
    public Event create(String title, LocalDate date, String venue, int capacity) {
        return events.save(new Event(title, date, venue, capacity));
    }

    @Transactional
    public Event book(Long eventId, String email) {
        Event event = events.findByIdForUpdate(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found."));
        User user = users.findByEmail(email.toLowerCase(Locale.ROOT)).orElseThrow();
        if (event.getAttendees().contains(user)) {
            throw new IllegalStateException("You have already booked this event.");
        }
        if (event.getSeatsLeft() <= 0) {
            throw new IllegalStateException("This event is sold out.");
        }
        event.getAttendees().add(user);
        return event;
    }

    @Transactional
    public Event cancel(Long eventId, String email) {
        Event event = events.findByIdForUpdate(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found."));
        User user = users.findByEmail(email.toLowerCase(Locale.ROOT)).orElseThrow();
        event.getAttendees().remove(user);
        return event;
    }

    @Transactional
    public boolean delete(Long eventId) {
        if (!events.existsById(eventId)) return false;
        events.deleteById(eventId);
        return true;
    }
}
