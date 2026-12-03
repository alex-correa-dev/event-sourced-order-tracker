import { useEffect, useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import { fetchTimeline, advanceOrder } from '../services/api';
import type { TimelineEntry } from '../types/order';
import { Timeline } from '../components/Timeline';
import './OrderDetail.scss';

export function OrderDetail() {
  const { id } = useParams<{ id: string }>();
  const [entries, setEntries] = useState<TimelineEntry[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [advancing, setAdvancing] = useState(false);

  useEffect(() => {
    if (!id) return;

    fetchTimeline(id)
      .then(setEntries)
      .catch((e) => setError(e.message))
      .finally(() => setLoading(false));
  }, [id]);

  async function handleAdvance() {
    if (!id) return;

    setAdvancing(true);
    setError(null);

    try {
      await advanceOrder(id);

      const updated = await fetchTimeline(id);

      setEntries(updated);
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Falha ao avançar o status');
    } finally {
      setAdvancing(false);
    }
  }

  if (loading) return <div className="loading">Carregando histórico...</div>;
  if (error) return <div className="error">{error}</div>;

  return (
    <div className="order-detail">
      <Link to="/" className="back-link">← Voltar</Link>
      <div className="order-detail-header">
        <h1>Histórico do Pedido</h1>
        <button
          className="advance-button"
          onClick={handleAdvance}
          disabled={advancing}
        >
          {advancing ? 'Avançando...' : 'Avançar status'}
        </button>
      </div>
      <Timeline entries={entries} />
    </div>
  );
}