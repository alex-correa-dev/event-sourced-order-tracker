package io.github.alexcorreadev.event_sourced_order_tracker.infrastructure.config;

import io.github.alexcorreadev.event_sourced_order_tracker.application.command.OrderCommandHandler;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@Profile("dev")
public class DevDataSeeder implements CommandLineRunner {

    private final OrderCommandHandler handler;

    public DevDataSeeder(OrderCommandHandler handler) {
        this.handler = handler;
    }

    @Override
    public void run(String... args) {
        String o1 = handler.createOrder("Notebook Dell", 1, new BigDecimal("4500.00"));
        handler.advance(o1, null, null); // paid
        handler.advance(o1, "WH-SP", null); // processed
        handler.advance(o1, null, "BR123456789"); // shipped
        handler.advance(o1, null, null); // delivered

        String o2 = handler.createOrder("Mouse Logitech", 2, new BigDecimal("150.00"));
        handler.advance(o2, null, null); // paid
        handler.advance(o2, "WH-RJ", null); // processed

        handler.createOrder("Teclado Mecânico", 1, new BigDecimal("350.00"));
    }
}