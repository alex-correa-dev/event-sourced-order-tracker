package io.github.alexcorreadev.event_sourced_order_tracker.interfaces.rest;

public record AdvanceOrderRequest(String warehouseId, String trackingNumber) {}