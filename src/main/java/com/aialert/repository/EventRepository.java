package com.aialert.repository;

import java.util.List;

import com.aialert.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findTop20ByOrderByCreatedAtDesc();
}