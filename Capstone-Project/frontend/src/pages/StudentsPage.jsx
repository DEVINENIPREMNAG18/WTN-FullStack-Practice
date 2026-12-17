import React, { useEffect, useState } from 'react';
import axiosClient from '../api/axiosClient';

export default function StudentsPage() {
  const [students, setStudents] = useState([]);
  const [search, setSearch] = useState('');
  const [form, setForm] = useState({ rollNumber: '', name: '', email: '', department: 'CSE', semester: 1, phone: '' });
  const [msg, setMsg] = useState('');

  const fetchStudents = async (query = '') => {
    const { data } = await axiosClient.get(`/students?search=${encodeURIComponent(query)}&page=0&size=20`);
    setStudents(data.content || []);
  };

  useEffect(() => { fetchStudents(); }, []);

  const handleCreate = async (e) => {
    e.preventDefault();
    await axiosClient.post('/students', { ...form, semester: Number(form.semester) });
    setMsg('Student registered & Kafka event published.');
    setForm({ rollNumber: '', name: '', email: '', department: 'CSE', semester: 1, phone: '' });
    fetchStudents(search);
  };

  const handleDelete = async (id) => {
    await axiosClient.delete(`/students/${id}`);
    fetchStudents(search);
  };

  return (
    <div className="container">
      <h2>Student Profile Management</h2>
      {msg && <div className="alert-ok">{msg}</div>}
      <div className="card">
        <h3>Register New Student</h3>
        <form onSubmit={handleCreate} className="grid-form">
          <input placeholder="Roll No (e.g. 21CSE001)" value={form.rollNumber} onChange={(e) => setForm({ ...form, rollNumber: e.target.value })} required />
          <input placeholder="Full Name" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} required />
          <input type="email" placeholder="Email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} required />
          <input placeholder="Department" value={form.department} onChange={(e) => setForm({ ...form, department: e.target.value })} required />
          <input type="number" min="1" max="8" placeholder="Semester" value={form.semester} onChange={(e) => setForm({ ...form, semester: e.target.value })} required />
          <input placeholder="Phone" value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} />
          <button type="submit">Add Student</button>
        </form>
      </div>

      <div className="card">
        <div style={{ display: 'flex', gap: 8, marginBottom: 12 }}>
          <input placeholder="Search by name or department..." value={search} onChange={(e) => setSearch(e.target.value)} />
          <button onClick={() => fetchStudents(search)}>Search</button>
        </div>
        <table>
          <thead>
            <tr><th>ID</th><th>Roll No</th><th>Name</th><th>Email</th><th>Dept</th><th>Sem</th><th>Action</th></tr>
          </thead>
          <tbody>
            {students.map((s) => (
              <tr key={s.id}>
                <td>{s.id}</td><td>{s.rollNumber}</td><td>{s.name}</td><td>{s.email}</td><td>{s.department}</td><td>{s.semester}</td>
                <td><button className="danger" onClick={() => handleDelete(s.id)}>Delete</button></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
