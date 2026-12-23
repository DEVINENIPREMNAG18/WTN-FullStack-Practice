import React from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { user, logout } = useAuth();
  const location = useLocation();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  const isActive = (path) => (location.pathname === path ? 'active' : '');

  return (
    <nav className="navbar">
      <Link to="/dashboard" className="nav-brand">
        LMS Portal
      </Link>
      <div className="nav-links">
        <Link to="/dashboard" className={isActive('/dashboard')}>Dashboard</Link>
        <Link to="/courses" className={isActive('/courses')}>Courses</Link>
        <Link to="/certificates" className={isActive('/certificates')}>Certificates & Kafka</Link>
        {(user?.role === 'ADMIN' || user?.role === 'INSTRUCTOR') && (
          <Link to="/users" className={isActive('/users')}>Users</Link>
        )}
      </div>
      <div className="nav-user">
        <span>{user?.fullName}</span>
        <span className={`role-badge ${user?.role}`}>{user?.role}</span>
        <button className="btn btn-outline btn-sm" onClick={handleLogout}>Logout</button>
      </div>
    </nav>
  );
}
