import type { TimelineEntry } from '../types/order';
import './Timeline.scss';

const eventIcons: Record<string, string> = {
  OrderCreatedEvent:   '📦',
  OrderPaidEvent:      '💳',
  OrderProcessedEvent: '⚙️',
  OrderShippedEvent:   '🚚',
  OrderDeliveredEvent: '✅',
};

function formatDate(iso: string): string {
  return new Date(iso).toLocaleString('pt-BR');
}

export function Timeline({ entries }: { entries: TimelineEntry[] }) {
  if (entries.length === 0) {
    return <p className="empty-timeline">Nenhum evento registrado.</p>;
  }

  return (
    <div className="timeline">
      {entries.map((entry, index) => (
        <div key={index} className="timeline-item">
          <div className="timeline-marker">
            <span className="timeline-icon">{eventIcons[entry.eventType] ?? '📌'}</span>
          </div>
          <div className="timeline-content">
            <div className="timeline-header">
              <strong>{entry.eventType.replace('Order', '').replace('Event', '')}</strong>
              <time>{formatDate(entry.occurredAt)}</time>
            </div>
            <p>{entry.description}</p>
          </div>
        </div>
      ))}
    </div>
  );
}