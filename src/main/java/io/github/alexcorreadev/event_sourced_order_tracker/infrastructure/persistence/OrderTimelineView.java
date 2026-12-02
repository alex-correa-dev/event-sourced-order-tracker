package io.github.alexcorreadev.event_sourced_order_tracker.infrastructure.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;

@Table("order_timeline_view")
public record OrderTimelineView(
    @Id Long id,
    String orderId,
    String eventType,
    String description,
    Instant occurredAt
) {}