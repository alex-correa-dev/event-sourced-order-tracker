package io.github.alexcorreadev.event_sourced_order_tracker.infrastructure.persistence;

import com.eventstore.dbclient.*;

import tools.jackson.databind.json.JsonMapper;
import io.github.alexcorreadev.event_sourced_order_tracker.application.port.EventStoreRepository;
import io.github.alexcorreadev.event_sourced_order_tracker.domain.event.*;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Repository
public class EventStoreDbRepository implements EventStoreRepository {

    private final EventStoreDBClient client;
    private final JsonMapper jsonMapper;

    public EventStoreDbRepository(EventStoreDBClient client, JsonMapper jsonMapper) {
        this.client = client;
        this.jsonMapper = jsonMapper;
}

    @Override
    public List<Object> load(String orderId) {
        List<Object> events = new ArrayList<>();
        ReadStreamOptions options = ReadStreamOptions.get()
                .forwards()
                .fromStart();

        try {
            ReadResult result = client.readStream("order-" + orderId, options).get();
            for (ResolvedEvent resolvedEvent : result.getEvents()) {
                RecordedEvent recordedEvent = resolvedEvent.getOriginalEvent();
                String eventType = recordedEvent.getEventType();
                byte[] data = recordedEvent.getEventData();
                events.add(deserialize(eventType, data));
            }
        } catch (Exception e) {
            Throwable cause = e.getCause();
            if (cause instanceof StreamNotFoundException) {
                return List.of(); // stream não existe, retorna lista vazia
            }
            throw new RuntimeException("Falha ao carregar stream: " + orderId, e);
        }
        return events;
    }

    @Override
    public void save(String orderId, List<Object> events, long expectedRevision) {
        String streamName = "order-" + orderId;
        List<EventData> eventDataList = events.stream()
                .map(this::serialize)
                .toList();

        AppendToStreamOptions options = AppendToStreamOptions.get()
                .expectedRevision(expectedRevision == -1L
                        ? ExpectedRevision.noStream()
                        : ExpectedRevision.expectedRevision(expectedRevision));

        try {
            client.appendToStream(streamName, options, eventDataList.toArray(new EventData[0])).get();
        } catch (Exception e) {
            throw new RuntimeException("Falha ao salvar eventos no stream: " + orderId, e);
        }
    }

    @Override
    public long getCurrentRevision(String orderId) {
        ReadStreamOptions options = ReadStreamOptions.get()
                .backwards()
                .fromEnd()
                .maxCount(1);
        try {
            ReadResult result = client.readStream("order-" + orderId, options).get();
            if (result.getEvents().isEmpty()) {
                return -1L;
            }
            return result.getEvents().get(0).getOriginalEvent().getRevision();
        } catch (Exception e) {
            return -1L;
        }
    }

    private EventData serialize(Object event) {
        try {
            String eventType = event.getClass().getSimpleName();
            byte[] data = jsonMapper.writeValueAsBytes(event);
            return EventData.builderAsJson(UUID.randomUUID(), eventType, data).build();
        } catch (Exception e) {
            throw new RuntimeException("Falha ao serializar evento: " + event.getClass(), e);
        }
    }

    private Object deserialize(String eventType, byte[] data) {
        try {
            return switch (eventType) {
                case "OrderCreatedEvent" -> jsonMapper.readValue(data, OrderCreatedEvent.class);
                case "OrderPaidEvent" -> jsonMapper.readValue(data, OrderPaidEvent.class);
                case "OrderProcessedEvent" -> jsonMapper.readValue(data, OrderProcessedEvent.class);
                case "OrderShippedEvent" -> jsonMapper.readValue(data, OrderShippedEvent.class);
                case "OrderDeliveredEvent" -> jsonMapper.readValue(data, OrderDeliveredEvent.class);
                default -> throw new IllegalArgumentException("Tipo de evento desconhecido: " + eventType);
            };
        } catch (Exception e) {
            throw new RuntimeException("Falha ao desserializar evento: " + eventType, e);
        }
    }
}