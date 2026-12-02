package io.github.alexcorreadev.event_sourced_order_tracker.infrastructure.projection;

import com.eventstore.dbclient.*;

import io.github.alexcorreadev.event_sourced_order_tracker.domain.event.*;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
@Profile("!test")
public class OrderProjectionListener {

    private static final Logger log = LoggerFactory.getLogger(OrderProjectionListener.class);

    private final EventStoreDBClient client;
    private final JsonMapper jsonMapper;
    private final OrderProjectionHandler handler;

    public OrderProjectionListener(EventStoreDBClient client, JsonMapper jsonMapper,
                                    OrderProjectionHandler handler) {
        this.client = client;
        this.jsonMapper = jsonMapper;
        this.handler = handler;
    }

    @PostConstruct
    public void subscribe() {
        EventStoreDBPersistentSubscriptionsClient psClient =
            EventStoreDBPersistentSubscriptionsClient.from(client);

        psClient.subscribeToStream("$ce-order", "order-projection-group",
            new PersistentSubscriptionListener() {
                @Override
                public void onConfirmation(PersistentSubscription subscription) {
                    log.info("Subscrição persistente confirmada: order-projection-group");
                }

                @Override
                public void onEvent(PersistentSubscription subscription, int retryCount, ResolvedEvent event) {
                    try {
                        log.info("Callback onEvent acionado: retryCount={}", retryCount);
                        RecordedEvent original = event.getOriginalEvent();
                        RecordedEvent resolvedEvent = event.getEvent();
                        RecordedEvent link = event.getLink();
                        log.info("Resolved original={}, event={}, link={}",
                            original == null ? null : original.getEventType() + "@" + original.getStreamId(),
                            resolvedEvent == null ? null : resolvedEvent.getEventType() + "@" + resolvedEvent.getStreamId(),
                            link == null ? null : link.getEventType() + "@" + link.getStreamId());

                        RecordedEvent resolved = original;
                        if (resolved == null || resolved.getEventType().equals("$>")) resolved = resolvedEvent;
                        if (resolved == null || resolved.getEventType().equals("$>")) resolved = link;

                        if (resolved == null) {
                            log.warn("Evento resolvido sem evento original/link");
                            subscription.ack(event);
                            return;
                        }
                        log.info("Evento resolvido: type={}, stream={}, position={}",
                            resolved.getEventType(), resolved.getStreamId(), resolved.getPosition());

                        if (resolved.getEventType().startsWith("$")) {
                            subscription.ack(event);
                            return;
                        }

                        log.info("Recebido evento {} da stream {}", resolved.getEventType(), resolved.getStreamId());
                        Object parsed = deserialize(resolved.getEventType(), resolved.getEventData());
                        handler.handle(parsed);
                        log.info("Projeção aplicada para evento {}", resolved.getEventType());
                        subscription.ack(event);
                    } catch (Exception ex) {
                        log.error("Falha ao processar evento", ex);
                        subscription.nack(NackAction.Retry, ex.getMessage(), event);
                    }
                }

                @Override
                public void onCancelled(PersistentSubscription subscription, Throwable exception) {
                    log.warn("Subscrição cancelada: {}", exception.getMessage());
                }
            }).join();
    }

    private Object deserialize(String type, byte[] data) {
        return switch (type) {
            case "OrderCreatedEvent" -> jsonMapper.readValue(data, OrderCreatedEvent.class);
            case "OrderPaidEvent" -> jsonMapper.readValue(data, OrderPaidEvent.class);
            case "OrderProcessedEvent" -> jsonMapper.readValue(data, OrderProcessedEvent.class);
            case "OrderShippedEvent" -> jsonMapper.readValue(data, OrderShippedEvent.class);
            case "OrderDeliveredEvent" -> jsonMapper.readValue(data, OrderDeliveredEvent.class);
            default -> throw new IllegalArgumentException("Tipo desconhecido: " + type);
        };
    }
}