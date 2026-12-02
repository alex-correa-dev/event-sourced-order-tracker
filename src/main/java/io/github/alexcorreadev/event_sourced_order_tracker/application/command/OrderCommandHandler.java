package io.github.alexcorreadev.event_sourced_order_tracker.application.command;

import io.github.alexcorreadev.event_sourced_order_tracker.application.port.EventStoreRepository;
import io.github.alexcorreadev.event_sourced_order_tracker.domain.event.OrderCreatedEvent;
import io.github.alexcorreadev.event_sourced_order_tracker.domain.model.Order;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

@Service
public class OrderCommandHandler {

    private final EventStoreRepository eventStoreRepository;

    public OrderCommandHandler(EventStoreRepository eventStoreRepository) {
        this.eventStoreRepository = eventStoreRepository;
    }

    public String createOrder(String productName, int quantity, BigDecimal price) {
        String orderId = UUID.randomUUID().toString();
        OrderCreatedEvent event = Order.create(orderId, productName, quantity, price);
        eventStoreRepository.save(orderId, List.of(event), -1L);
        return orderId;
    }

    public void pay(String orderId) {
        applyAction(orderId, Order::pay);
    }

    public void process(String orderId, String warehouseId) {
        applyAction(orderId, order -> order.process(warehouseId));
    }

    public void ship(String orderId, String trackingNumber) {
        applyAction(orderId, order -> order.ship(trackingNumber));
    }

    public void deliver(String orderId) {
        applyAction(orderId, Order::deliver);
    }

    /**
     * Método público usado pelo endpoint /advance.
     * Decide o próximo passo com base no estado atual do pedido.
     */
    public void advance(String orderId, String warehouseId, String trackingNumber) {
        var history = eventStoreRepository.load(orderId);
        if (history.isEmpty()) throw new IllegalArgumentException("Pedido não encontrado: " + orderId);
        var order = Order.reconstitute(history);
        long revision = history.size() - 1L;

        switch (order.getStatus()) {
            case CREATED -> order.pay();
            case PAID -> order.process(warehouseId != null ? warehouseId : "WH-DEFAULT");
            case PROCESSED -> order.ship(trackingNumber != null ? trackingNumber : "TRK-" + orderId.substring(0, 8));
            case SHIPPED -> order.deliver();
            case DELIVERED -> throw new IllegalStateException("Pedido já entregue");
        }

        eventStoreRepository.save(orderId, order.getUncommittedEvents(), revision);
        order.clearUncommittedEvents();
    }

    /**
     * Método privado genérico: carrega o histórico, reconstrói o Aggregate,
     * executa a ação (que gera os eventos) e persiste.
     */
    private void applyAction(String orderId, Function<Order, Object> action) {
        List<Object> history = eventStoreRepository.load(orderId);
        if (history.isEmpty()) {
            throw new IllegalArgumentException("Pedido não encontrado: " + orderId);
        }
        Order order = Order.reconstitute(history);
        long currentRevision = history.size() - 1L;

        action.apply(order); // executa a lógica, pode lançar exceção

        List<Object> uncommitted = order.getUncommittedEvents();
        eventStoreRepository.save(orderId, uncommitted, currentRevision);
        order.clearUncommittedEvents();
    }
}