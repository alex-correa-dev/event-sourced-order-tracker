package io.github.alexcorreadev.event_sourced_order_tracker.interfaces.rest;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderResponse(
    String orderId, String productName, int quantity,
    BigDecimal price, String currentStatus, String trackingNumber, Instant updatedAt
) {}