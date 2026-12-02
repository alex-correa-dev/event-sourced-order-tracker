package io.github.alexcorreadev.event_sourced_order_tracker.domain.event;

import java.time.Instant;

public record OrderPaidEvent(String orderId, Instant occurredAt) {}