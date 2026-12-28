package com.aialert.service;

import com.aialert.model.Event;
import com.aialert.repository.EventRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class EventService {
    private final EventRepository events;
    private final AlertService alerts;

    public EventService(EventRepository events,AlertService alerts) {
        this.events = events;
        this.alerts = alerts;

    }

    public List<Event> list() {
        return events.findTop20ByOrderByCreatedAtDesc();
    }

    public Event addUnknown(String snapshot) {
        Event saved = events.save(new Event("Unknown", snapshot));
        alerts.send(snapshot);
        return saved;
    }

    public void delete(Long id) {
        events.deleteById(id);
    }
}