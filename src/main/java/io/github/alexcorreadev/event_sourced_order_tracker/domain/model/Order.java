package io.github.alexcorreadev.event_sourced_order_tracker.domain.model;

import io.github.alexcorreadev.event_sourced_order_tracker.domain.event.*;
import io.github.alexcorreadev.event_sourced_order_tracker.domain.exception.InvalidOrderStateException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class Order {

    private String orderId;
    private String productName;
    private int quantity;
    private BigDecimal price;
    private OrderStatus status;
    private String trackingNumber;

    private final List<Object> uncommittedEvents = new ArrayList<>();

    private Order() {}

    /**
     * Cria um novo pedido a partir do comando de criação.
     * Retorna o evento gerado; o caller deve persistir.
     */
    public static OrderCreatedEvent create(String orderId, String productName, int quantity, BigDecimal price) {
        return new OrderCreatedEvent(orderId, productName, quantity, price, Instant.now());
    }

    /**
     * Reconstrói o Aggregate a partir do histórico de eventos.
     */
    public static Order reconstitute(List<Object> events) {
        Order order = new Order();
        events.forEach(order::apply);
        return order;
    }

    public OrderPaidEvent pay() {
        if (status != OrderStatus.CREATED) {
            throw new InvalidOrderStateException("Pedido não pode ser pago no estado: " + status);
        }
        OrderPaidEvent event = new OrderPaidEvent(orderId, Instant.now());
        apply(event);
        uncommittedEvents.add(event);
        return event;
    }

    public OrderProcessedEvent process(String warehouseId) {
        if (status != OrderStatus.PAID) {
            throw new InvalidOrderStateException("Pedido não pode ser processado no estado: " + status);
        }
        OrderProcessedEvent event = new OrderProcessedEvent(orderId, warehouseId, Instant.now());
        apply(event);
        uncommittedEvents.add(event);
        return event;
    }

    public OrderShippedEvent ship(String trackingNumber) {
        if (status != OrderStatus.PROCESSED) {
            throw new InvalidOrderStateException("Pedido não pode ser enviado no estado: " + status);
        }
        OrderShippedEvent event = new OrderShippedEvent(orderId, trackingNumber, Instant.now());
        apply(event);
        uncommittedEvents.add(event);
        return event;
    }

    public OrderDeliveredEvent deliver() {
        if (status != OrderStatus.SHIPPED) {
            throw new InvalidOrderStateException("Pedido não pode ser entregue no estado: " + status);
        }
        OrderDeliveredEvent event = new OrderDeliveredEvent(orderId, Instant.now());
        apply(event);
        uncommittedEvents.add(event);
        return event;
    }

    /**
     * Aplica um evento ao estado do Aggregate. Usado tanto na reconstrução quanto após gerar novos eventos.
     */
    private void apply(Object event) {
        if (event instanceof OrderCreatedEvent e) {
            this.orderId = e.orderId();
            this.productName = e.productName();
            this.quantity = e.quantity();
            this.price = e.price();
            this.status = OrderStatus.CREATED;
        } else if (event instanceof OrderPaidEvent) {
            this.status = OrderStatus.PAID;
        } else if (event instanceof OrderProcessedEvent) {
            this.status = OrderStatus.PROCESSED;
        } else if (event instanceof OrderShippedEvent e) {
            this.status = OrderStatus.SHIPPED;
            this.trackingNumber = e.trackingNumber();
        } else if (event instanceof OrderDeliveredEvent) {
            this.status = OrderStatus.DELIVERED;
        } else {
            throw new IllegalArgumentException("Evento desconhecido: " + event.getClass());
        }
    }

    public List<Object> getUncommittedEvents() {
        return List.copyOf(uncommittedEvents);
    }

    public void clearUncommittedEvents() {
        uncommittedEvents.clear();
    }

    public String getOrderId() { return orderId; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public BigDecimal getPrice() { return price; }
    public OrderStatus getStatus() { return status; }
    public String getTrackingNumber() { return trackingNumber; }
}