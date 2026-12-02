package io.github.alexcorreadev.event_sourced_order_tracker.interfaces.rest;

import java.math.BigDecimal;

public record CreateOrderRequest(String productName, int quantity, BigDecimal price) {}