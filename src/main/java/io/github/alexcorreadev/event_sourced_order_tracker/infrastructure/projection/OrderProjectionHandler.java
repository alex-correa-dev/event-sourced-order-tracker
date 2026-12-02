package io.github.alexcorreadev.event_sourced_order_tracker.infrastructure.projection;

import io.github.alexcorreadev.event_sourced_order_tracker.domain.event.*;
import io.github.alexcorreadev.event_sourced_order_tracker.infrastructure.persistence.*;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Component
public class OrderProjectionHandler {

    private final OrderListViewRepository listViewRepository;
    private final OrderTimelineViewRepository timelineRepository;

    public OrderProjectionHandler(OrderListViewRepository listViewRepository,
                                  OrderTimelineViewRepository timelineRepository) {
        this.listViewRepository = listViewRepository;
        this.timelineRepository = timelineRepository;
    }

    @Transactional
    public void handle(Object event) {
        if (event instanceof OrderCreatedEvent e) {
            listViewRepository.save(new OrderListView(
                e.orderId(), e.productName(), e.quantity(), e.price(),
                "CREATED", null, e.occurredAt()).markAsNew());
            timelineRepository.save(new OrderTimelineView(
                null, e.orderId(), "OrderCreatedEvent",
                "Pedido criado: " + e.productName(), e.occurredAt()));
        } else if (event instanceof OrderPaidEvent e) {
            updateStatus(e.orderId(), "PAID", null, e.occurredAt());
            timelineRepository.save(new OrderTimelineView(
                null, e.orderId(), "OrderPaidEvent", "Pagamento confirmado", e.occurredAt()));
        } else if (event instanceof OrderProcessedEvent e) {
            updateStatus(e.orderId(), "PROCESSED", null, e.occurredAt());
            timelineRepository.save(new OrderTimelineView(
                null, e.orderId(), "OrderProcessedEvent",
                "Em separação no armazém " + e.warehouseId(), e.occurredAt()));
        } else if (event instanceof OrderShippedEvent e) {
            updateStatus(e.orderId(), "SHIPPED", e.trackingNumber(), e.occurredAt());
            timelineRepository.save(new OrderTimelineView(
                null, e.orderId(), "OrderShippedEvent",
                "Enviado. Rastreio: " + e.trackingNumber(), e.occurredAt()));
        } else if (event instanceof OrderDeliveredEvent e) {
            updateStatus(e.orderId(), "DELIVERED", null, e.occurredAt());
            timelineRepository.save(new OrderTimelineView(
                null, e.orderId(), "OrderDeliveredEvent", "Entregue", e.occurredAt()));
        }
    }

    private void updateStatus(String orderId, String status, String trackingNumber, Instant when) {
        listViewRepository.findById(orderId).ifPresent(current ->
            listViewRepository.save(new OrderListView(
                current.getOrderId(), current.getProductName(), current.getQuantity(),
                current.getPrice(), status,
                trackingNumber != null ? trackingNumber : current.getTrackingNumber(),
                when)));
    }
}