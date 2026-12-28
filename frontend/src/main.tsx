import { createRoot } from 'react-dom/client';
import { BrowserRouter, Link, Navigate, Route, Routes } from 'react-router-dom';
import { session } from './api';
import Login from './Login';
import Books from './Books';
import { OrderDetail, Orders } from './Orders';
import Assistant from './Assistant';
import './style.css';

const Private = ({ children }: any) => (session() ? children : <Navigate to="/login" />);
const logout = () => { sessionStorage.clear(); location.href = '/login'; };

createRoot(document.getElementById('root')).render(
  <BrowserRouter>
    {session() && (
      <nav>
        <Link to="/">Books</Link><Link to="/orders">Orders</Link><Link to="/assistant">AI Assistant</Link>
        <span>{session().role}</span><button onClick={logout}>Log out</button>
      </nav>
    )}
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/" element={<Private><Books /></Private>} />
      <Route path="/orders" element={<Private><Orders /></Private>} />
      <Route path="/orders/:number" element={<Private><OrderDetail /></Private>} />
      <Route path="/assistant" element={<Private><Assistant /></Private>} />
    </Routes>
  </BrowserRouter>
);
