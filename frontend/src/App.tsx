import { BrowserRouter, Routes, Route } from 'react-router-dom';
import { OrderList } from './pages/OrderList';
import { OrderDetail } from './pages/OrderDetail';
import './App.scss';

export default function App() {
  return (
    <BrowserRouter>
      <div className="app-container">
        <Routes>
          <Route path="/" element={<OrderList />} />
          <Route path="/orders/:id" element={<OrderDetail />} />
        </Routes>
      </div>
    </BrowserRouter>
  );
}