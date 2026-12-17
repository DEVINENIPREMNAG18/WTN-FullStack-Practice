import React from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function DashboardPage() {
  const { user } = useAuth();

  return (
    <div className="container">
      <div className="card">
        <h1>Welcome, {user?.fullName}</h1>
        <p style={{ color: '#475569' }}>Role: <span className="badge">{user?.role}</span> · Signed in as {user?.email}</p>
      </div>
      <div className="grid-3">
        <div className="card">
          <h3>Student Profiles</h3>
          <p>Register students, search by department, and view aggregated academic profiles.</p>
          <Link to="/students"><button>Open Students</button></Link>
        </div>
        <div className="card">
          <h3>Courses &amp; Enrollments</h3>
          <p>Manage university courses, assigned faculty, credits, and student enrollments.</p>
          <Link to="/courses"><button>Open Courses</button></Link>
        </div>
        <div className="card">
          <h3>Marks &amp; Reports</h3>
          <p>Enter internal/external marks, record attendance, and generate GPA reports.</p>
          <Link to="/marks"><button>Open Marks</button></Link>
        </div>
      </div>
    </div>
  );
}
