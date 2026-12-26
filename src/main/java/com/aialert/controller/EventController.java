package com.aialert.controller;

import com.aialert.model.Event;
import com.aialert.service.EventService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/events")
public class EventController {

    record EventRequest(@NotBlank @Size(max = 200000) String snapshot) {}

    private final EventService events;

    public EventController(EventService events) {
        this.events = events;
    }

    @GetMapping
    public List<Event> list() {
        return events.list();
    }

    @PostMapping
    public Event add(@Valid @RequestBody EventRequest request) {
        return events.addUnknown(request.snapshot());
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        events.delete(id);
    }
}