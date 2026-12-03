import type { OrderSummary, TimelineEntry } from '../types/order';

export async function fetchOrders(): Promise<OrderSummary[]> {
  const res = await fetch('/api/orders');

  if (!res.ok) throw new Error('Falha ao carregar pedidos');

  return res.json();
}

export async function fetchTimeline(orderId: string): Promise<TimelineEntry[]> {
  const res = await fetch(`/api/orders/${orderId}/timeline`);

  if (!res.ok) throw new Error('Falha ao carregar timeline');

  return res.json();
}

export async function advanceOrder(orderId: string): Promise<void> {
  const res = await fetch(`/api/orders/${orderId}/advance`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({}),
  });

  if (!res.ok) {
    const problem = await res.json().catch(() => null);
    
    throw new Error(problem?.detail ?? 'Falha ao avançar o status do pedido');
  }
}