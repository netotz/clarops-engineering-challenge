package com.clara.challenge.features.event;

import com.clara.challenge.models.event.Event;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<Event, Long> {}
