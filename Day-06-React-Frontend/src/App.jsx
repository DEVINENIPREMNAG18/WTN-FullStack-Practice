import React, { useEffect, useState } from 'react';
import axios from 'axios';

const API_URL = 'http://localhost:8084/students';

export default function App() {
  const [students, setStudents] = useState([]);
  const [form, setForm] = useState({ name: '', email: '', department: 'CSE', cgpa: '' });
  const [error, setError] = useState('');

  const loadStudents = async () => {
    try {
      const { data } = await axios.get(API_URL);
      setStudents(data);
    } catch {
      setError('Start Day-04 backend on http://localhost:8084 to connect live API.');
    }
  };

  useEffect(() => { loadStudents(); }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    if (!form.name.trim() || !form.email.includes('@')) {
      setError('Please enter a valid student name and email.');
      return;
    }
    try {
      await axios.post(API_URL, { ...form, cgpa: parseFloat(form.cgpa || '0') });
      setForm({ name: '', email: '', department: 'CSE', cgpa: '' });
      loadStudents();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to add student.');
    }
  };

  const handleDelete = async (id) => {
    await axios.delete(`${API_URL}/${id}`);
    loadStudents();
  };

  return (
    <div style={{ maxWidth: 840, margin: '2rem auto', fontFamily: 'system-ui, sans-serif', padding: '0 1rem' }}>
      <h1>Student Directory (React + Axios Lab)</h1>
      {error && <p style={{ color: '#b91c1c', background: '#fee2e2', padding: '0.75rem', borderRadius: 6 }}>{error}</p>}
      <form onSubmit={handleSubmit} style={{ display: 'grid', gridTemplateColumns: '1fr 1fr 120px 100px auto', gap: 8, marginBottom: 20 }}>
        <input placeholder="Full Name" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} required />
        <input type="email" placeholder="Email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} required />
        <input placeholder="Dept" value={form.department} onChange={(e) => setForm({ ...form, department: e.target.value })} required />
        <input type="number" step="0.01" min="0" max="10" placeholder="CGPA" value={form.cgpa} onChange={(e) => setForm({ ...form, cgpa: e.target.value })} required />
        <button type="submit">Add</button>
      </form>
      <table width="100%" cellPadding="8" style={{ borderCollapse: 'collapse' }}>
        <thead>
          <tr style={{ background: '#f1f5f9', textAlign: 'left' }}>
            <th>ID</th><th>Name</th><th>Email</th><th>Dept</th><th>CGPA</th><th>Action</th>
          </tr>
        </thead>
        <tbody>
          {students.map((s) => (
            <tr key={s.id} style={{ borderBottom: '1px solid #e2e8f0' }}>
              <td>{s.id}</td><td>{s.name}</td><td>{s.email}</td><td>{s.department}</td><td>{s.cgpa}</td>
              <td><button onClick={() => handleDelete(s.id)}>Delete</button></td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
