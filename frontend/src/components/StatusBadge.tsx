import './StatusBadge.scss';

const statusConfig: Record<string, { label: string; color: string }> = {
  CREATED:   { label: 'Criado',       color: '#6b7280' },
  PAID:      { label: 'Pago',         color: '#3b82f6' },
  PROCESSED: { label: 'Processando',  color: '#f59e0b' },
  SHIPPED:   { label: 'Enviado',      color: '#8b5cf6' },
  DELIVERED: { label: 'Entregue',     color: '#10b981' },
};

export function StatusBadge({ status }: { status: string }) {
  const config = statusConfig[status] ?? { label: status, color: '#6b7280' };
  return (
    <span className="status-badge" style={{ backgroundColor: config.color }}>
      {config.label}
    </span>
  );
}