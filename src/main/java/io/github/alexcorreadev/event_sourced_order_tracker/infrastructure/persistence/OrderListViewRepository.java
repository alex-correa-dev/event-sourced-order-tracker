package io.github.alexcorreadev.event_sourced_order_tracker.infrastructure.persistence;

import org.springframework.data.repository.ListCrudRepository;
import java.util.List;

public interface OrderListViewRepository extends ListCrudRepository<OrderListView, String> {
    List<OrderListView> findAllByOrderByUpdatedAtDesc();
}