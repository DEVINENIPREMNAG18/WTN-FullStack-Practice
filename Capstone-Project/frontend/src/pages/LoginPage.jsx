import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function LoginPage() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    try {
      await login(email, password);
      navigate('/dashboard');
    } catch (err) {
      setError(err.response?.data?.message || 'Invalid email or password (ensure API Gateway is running on port 8080).');
    }
  };

  return (
    <div className="auth-box card">
      <h2>Sign In — Student Management System</h2>
      {error && <div className="alert-error">{error}</div>}
      <form onSubmit={handleSubmit} style={{ display: 'grid', gap: '0.85rem' }}>
        <input type="email" placeholder="University Email" value={email} onChange={(e) => setEmail(e.target.value)} required />
        <input type="password" placeholder="Password" value={password} onChange={(e) => setPassword(e.target.value)} required />
        <button type="submit">Login</button>
      </form>
      <p style={{ marginTop: '1rem', color: '#475569' }}>
        New user? <Link to="/register">Register account</Link>
      </p>
    </div>
  );
}
