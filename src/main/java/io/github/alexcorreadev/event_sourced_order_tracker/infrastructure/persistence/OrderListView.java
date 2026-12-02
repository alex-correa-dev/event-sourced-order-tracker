package io.github.alexcorreadev.event_sourced_order_tracker.infrastructure.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.Instant;

@Table("order_list_view")
public class OrderListView implements Persistable<String> {

    @Id
    private String orderId;
    private String productName;
    private int quantity;
    private BigDecimal price;
    private String currentStatus;
    private String trackingNumber;
    private Instant updatedAt;

    @Transient
    private boolean newEntity;

    public OrderListView(String orderId, String productName, int quantity, BigDecimal price,
                         String currentStatus, String trackingNumber, Instant updatedAt) {
        this.orderId = orderId;
        this.productName = productName;
        this.quantity = quantity;
        this.price = price;
        this.currentStatus = currentStatus;
        this.trackingNumber = trackingNumber;
        this.updatedAt = updatedAt;
        this.newEntity = false;
    }

    public OrderListView() {
    }

    public OrderListView markAsNew() {
        this.newEntity = true;
        return this;
    }

    @Override
    public String getId() {
        return orderId;
    }

    @Override
    public boolean isNew() {
        return newEntity;
    }

    public String getOrderId() { return orderId; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public BigDecimal getPrice() { return price; }
    public String getCurrentStatus() { return currentStatus; }
    public String getTrackingNumber() { return trackingNumber; }
    public Instant getUpdatedAt() { return updatedAt; }

    public void setOrderId(String orderId) { this.orderId = orderId; }
    public void setProductName(String productName) { this.productName = productName; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public void setCurrentStatus(String currentStatus) { this.currentStatus = currentStatus; }
    public void setTrackingNumber(String trackingNumber) { this.trackingNumber = trackingNumber; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}