package io.github.alexcorreadev.event_sourced_order_tracker.application.command;

import io.github.alexcorreadev.event_sourced_order_tracker.application.port.EventStoreRepository;
import io.github.alexcorreadev.event_sourced_order_tracker.domain.event.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class OrderCommandHandlerTest {

    private final EventStoreRepository repository = mock(EventStoreRepository.class);
    private final OrderCommandHandler handler = new OrderCommandHandler(repository);

    @Test
    void deveCriarPedidoESalvarEvento() {
        String id = handler.createOrder("Notebook", 1, BigDecimal.TEN);

        verify(repository).save(eq(id), anyList(), eq(-1L));
    }

    @Test
    void deveAvancarPedidoCriadoParaPago() {
        OrderCreatedEvent created = new OrderCreatedEvent("o1", "Notebook", 1, BigDecimal.TEN,
                java.time.Instant.now());
        when(repository.load("o1")).thenReturn(List.of(created));

        handler.advance("o1", null, null);

        verify(repository).save(eq("o1"), argThat(events ->
                events.size() == 1 && events.get(0) instanceof OrderPaidEvent), eq(0L));
    }

    @Test
    void deveLancarExcecaoQuandoPedidoNaoExiste() {
        when(repository.load("inexistente")).thenReturn(List.of());

        assertThatThrownBy(() -> handler.advance("inexistente", null, null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}