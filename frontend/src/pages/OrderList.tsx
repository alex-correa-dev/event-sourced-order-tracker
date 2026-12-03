import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { fetchOrders } from '../services/api';
import type { OrderSummary } from '../types/order';
import { StatusBadge } from '../components/StatusBadge';
import './OrderList.scss';

export function OrderList() {
  const [orders, setOrders] = useState<OrderSummary[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    fetchOrders()
      .then(setOrders)
      .catch((e) => setError(e.message))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <div className="loading">Carregando pedidos...</div>;
  if (error) return <div className="error">{error}</div>;
  if (orders.length === 0) return <p>Nenhum pedido encontrado.</p>;

  return (
    <div className="order-list">
      <h1>Meus Pedidos</h1>
      <table>
        <thead>
          <tr>
            <th>Produto</th>
            <th>Qtd</th>
            <th>Status</th>
            <th>Última atualização</th>
          </tr>
        </thead>
        <tbody>
          {orders.map((order) => (
            <tr key={order.orderId}>
              <td>
                <Link to={`/orders/${order.orderId}`}>{order.productName}</Link>
              </td>
              <td>{order.quantity}</td>
              <td><StatusBadge status={order.currentStatus} /></td>
              <td>{new Date(order.updatedAt).toLocaleString('pt-BR')}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}