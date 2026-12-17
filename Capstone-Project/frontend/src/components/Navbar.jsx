import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  if (!user) return null;

  return (
    <header className="navbar">
      <strong>SMS Capstone Portal</strong>
      <nav className="nav-links">
        <Link to="/dashboard">Dashboard</Link>
        <Link to="/students">Students</Link>
        <Link to="/courses">Courses</Link>
        <Link to="/marks">Marks &amp; Attendance</Link>
        <span className="badge">{user.role}</span>
        <button className="secondary" onClick={() => { logout(); navigate('/login'); }}>Logout</button>
      </nav>
    </header>
  );
}
