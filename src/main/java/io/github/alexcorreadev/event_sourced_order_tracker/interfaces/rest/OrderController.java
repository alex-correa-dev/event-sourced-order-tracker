package io.github.alexcorreadev.event_sourced_order_tracker.interfaces.rest;

import io.github.alexcorreadev.event_sourced_order_tracker.application.command.OrderCommandHandler;
import io.github.alexcorreadev.event_sourced_order_tracker.infrastructure.persistence.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderCommandHandler commandHandler;
    private final OrderListViewRepository listViewRepository;
    private final OrderTimelineViewRepository timelineRepository;

    public OrderController(OrderCommandHandler commandHandler,
                           OrderListViewRepository listViewRepository,
                           OrderTimelineViewRepository timelineRepository) {
        this.commandHandler = commandHandler;
        this.listViewRepository = listViewRepository;
        this.timelineRepository = timelineRepository;
    }

    @GetMapping
    public List<OrderResponse> list() {
        return listViewRepository.findAllByOrderByUpdatedAtDesc().stream()
                .map(o -> new OrderResponse(o.getOrderId(), o.getProductName(), o.getQuantity(),
                        o.getPrice(), o.getCurrentStatus(), o.getTrackingNumber(), o.getUpdatedAt()))
                .toList();
    }

    @GetMapping("/{id}/timeline")
    public ResponseEntity<List<TimelineEntry>> timeline(@PathVariable String id) {
        var entries = timelineRepository.findByOrderIdOrderByOccurredAtAsc(id).stream()
                .map(t -> new TimelineEntry(t.eventType(), t.description(), t.occurredAt()))
                .toList();
        return ResponseEntity.ok(entries);
    }

    @PostMapping
    public ResponseEntity<String> create(@RequestBody CreateOrderRequest request) {
        String orderId = commandHandler.createOrder(request.productName(), request.quantity(), request.price());
        return ResponseEntity.accepted().body(orderId);
    }

    @PostMapping("/{id}/advance")
    public ResponseEntity<Void> advance(@PathVariable String id, @RequestBody AdvanceOrderRequest request) {
        commandHandler.advance(id, request.warehouseId(), request.trackingNumber());
        return ResponseEntity.accepted().build();
    }
}