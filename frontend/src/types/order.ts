export interface OrderSummary {
  orderId: string;
  productName: string;
  quantity: number;
  price: number;
  currentStatus: string;
  trackingNumber: string | null;
  updatedAt: string;
}

export interface TimelineEntry {
  eventType: string;
  description: string;
  occurredAt: string;
}