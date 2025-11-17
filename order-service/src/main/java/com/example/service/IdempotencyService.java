package com.example.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;


@Service
@Slf4j
public class IdempotencyService {

    private final Set<String> processedEvents = ConcurrentHashMap.newKeySet();

    public boolean isProcessed(String eventKey) {
        return processedEvents.contains(eventKey);
    }

    public void markAsProcessed(String eventKey) {
        processedEvents.add(eventKey);
        log.debug("Marked event as processed: {}", eventKey);
    }

    public String generateEventKey(Long orderId, String eventType) {
        return orderId + ":" + eventType;
    }
}


