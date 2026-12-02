
package io.github.alexcorreadev.infrastructure.projection;

import io.github.alexcorreadev.event_sourced_order_tracker.domain.event.OrderCreatedEvent;
import io.github.alexcorreadev.event_sourced_order_tracker.infrastructure.persistence.*;
import io.github.alexcorreadev.event_sourced_order_tracker.infrastructure.projection.OrderProjectionHandler;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OrderProjectionHandlerTest {

    private final OrderListViewRepository listViewRepo = mock(OrderListViewRepository.class);
    private final OrderTimelineViewRepository timelineRepo = mock(OrderTimelineViewRepository.class);
    private final OrderProjectionHandler handler = new OrderProjectionHandler(listViewRepo, timelineRepo);

    @Test
    void deveProjetarOrderCreatedEvent() {
        var event = new OrderCreatedEvent("o1", "Notebook", 1, BigDecimal.TEN, Instant.now());

        handler.handle(event);

        ArgumentCaptor<OrderListView> captor = ArgumentCaptor.forClass(OrderListView.class);
        verify(listViewRepo).save(captor.capture());
        assertThat(captor.getValue().getCurrentStatus()).isEqualTo("CREATED");
        assertThat(captor.getValue().getOrderId()).isEqualTo("o1");
        verify(timelineRepo).save(any(OrderTimelineView.class));
    }

    @Test
    void deveAtualizarStatusAoProjetarOrderPaidEvent() {
        when(listViewRepo.findById("o1")).thenReturn(Optional.of(
            new OrderListView("o1", "Notebook", 1, BigDecimal.TEN, "CREATED", null, Instant.now())));

        handler.handle(new io.github.alexcorreadev.event_sourced_order_tracker.domain.event.OrderPaidEvent("o1", Instant.now()));

        ArgumentCaptor<OrderListView> captor = ArgumentCaptor.forClass(OrderListView.class);
        verify(listViewRepo).save(captor.capture());
        assertThat(captor.getValue().getCurrentStatus()).isEqualTo("PAID");
    }
}