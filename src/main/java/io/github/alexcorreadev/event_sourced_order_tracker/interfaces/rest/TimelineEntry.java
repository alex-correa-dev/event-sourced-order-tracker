package io.github.alexcorreadev.event_sourced_order_tracker.interfaces.rest;

import java.time.Instant;

public record TimelineEntry(String eventType, String description, Instant occurredAt) {}