package com.aialert.service;

import com.aialert.model.Event;
import com.aialert.repository.EventRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class EventService {
    private final EventRepository events;

    public EventService(EventRepository events) {
        this.events = events;
    }

    public List<Event> list() {
        return events.findTop20ByOrderByCreatedAtDesc();
    }

    public Event addUnknown(String snapshot) {
        return events.save(new Event("Unknown", snapshot));
    }

    public void delete(Long id) {
        events.deleteById(id);
    }
}