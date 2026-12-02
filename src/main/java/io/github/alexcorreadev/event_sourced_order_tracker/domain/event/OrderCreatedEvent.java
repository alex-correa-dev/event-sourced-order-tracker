package io.github.alexcorreadev.event_sourced_order_tracker.domain.event;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderCreatedEvent(
    String orderId,
    String productName,
    int quantity,
    BigDecimal price,
    Instant occurredAt
) {}