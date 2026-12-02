package io.github.alexcorreadev.event_sourced_order_tracker.infrastructure.persistence;

import org.springframework.data.repository.ListCrudRepository;
import java.util.List;

public interface OrderTimelineViewRepository extends ListCrudRepository<OrderTimelineView, Long> {
    List<OrderTimelineView> findByOrderIdOrderByOccurredAtAsc(String orderId);
}