package io.github.alexcorreadev.domain.model;

import io.github.alexcorreadev.event_sourced_order_tracker.domain.event.*;
import io.github.alexcorreadev.event_sourced_order_tracker.domain.exception.InvalidOrderStateException;
import io.github.alexcorreadev.event_sourced_order_tracker.domain.model.Order;
import io.github.alexcorreadev.event_sourced_order_tracker.domain.model.OrderStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

class OrderTest {

    @Test
    void deveCriarPedidoComEstadoInicialCorreto() {
        OrderCreatedEvent event = Order.create("order-1", "Notebook", 1, BigDecimal.valueOf(3500));

        Order order = Order.reconstitute(List.of(event));

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CREATED);
        assertThat(order.getOrderId()).isEqualTo("order-1");
        assertThat(order.getProductName()).isEqualTo("Notebook");
    }

    @Test
    void devePagarPedidoCriado() {
        OrderCreatedEvent created = Order.create("order-1", "Notebook", 1, BigDecimal.valueOf(3500));
        Order order = Order.reconstitute(List.of(created));

        OrderPaidEvent paid = order.pay();

        assertThat(paid.orderId()).isEqualTo("order-1");
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PAID);
        assertThat(order.getUncommittedEvents()).hasSize(1);
    }

    @Test
    void naoDevePagarPedidoJaPago() {
        OrderCreatedEvent created = Order.create("order-1", "Notebook", 1, BigDecimal.valueOf(3500));
        Order order = Order.reconstitute(List.of(created));
        order.pay();
        order.clearUncommittedEvents();

        assertThatThrownBy(order::pay)
                .isInstanceOf(InvalidOrderStateException.class)
                .hasMessageContaining("PAID");
    }

    @Test
    void naoDeveEnviarPedidoNaoProcessado() {
        OrderCreatedEvent created = Order.create("order-1", "Notebook", 1, BigDecimal.valueOf(3500));
        Order order = Order.reconstitute(List.of(created));

        assertThatThrownBy(() -> order.ship("TRACK-123"))
                .isInstanceOf(InvalidOrderStateException.class)
                .hasMessageContaining("CREATED");
    }

    @Test
    void deveSeguirFluxoCompletoAteEntrega() {
        OrderCreatedEvent created = Order.create("order-1", "Notebook", 1, BigDecimal.valueOf(3500));
        Order order = Order.reconstitute(List.of(created));

        order.pay();
        order.clearUncommittedEvents();
        order.process("WH-01");
        order.clearUncommittedEvents();
        order.ship("TRACK-123");
        order.clearUncommittedEvents();
        order.deliver();

        assertThat(order.getStatus()).isEqualTo(OrderStatus.DELIVERED);
        assertThat(order.getTrackingNumber()).isEqualTo("TRACK-123");
    }
}