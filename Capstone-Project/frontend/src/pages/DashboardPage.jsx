import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../api/client';
import { useAuth } from '../context/AuthContext';

export default function DashboardPage() {
  const { user } = useAuth();
  const [stats, setStats] = useState({ courses: 0, enrollments: 0, certificates: 0, notifications: 0 });
  const [myEnrollments, setMyEnrollments] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    async function load() {
      try {
        const [coursesRes, enrollRes, certRes, notifRes] = await Promise.all([
          api.get('/api/courses?size=50'),
          user.role === 'STUDENT'
            ? api.get(`/api/enrollments/student/${user.userId}`)
            : api.get('/api/enrollments'),
          user.role === 'STUDENT'
            ? api.get(`/api/certificates/student/${user.userId}`)
            : api.get('/api/certificates'),
          api.get('/api/certificates/notifications')
        ]);

        const courseList = coursesRes.data?.content || [];
        setMyEnrollments(enrollRes.data || []);
        setStats({
          courses: courseList.length,
          enrollments: (enrollRes.data || []).length,
          certificates: (certRes.data || []).length,
          notifications: (notifRes.data || []).length
        });
      } catch (err) {
        console.error('Dashboard load error:', err);
      } finally {
        setLoading(false);
      }
    }
    load();
  }, [user]);

  return (
    <div className="container">
      <div className="page-header">
        <div>
          <h1>Welcome, {user.fullName}</h1>
          <p style={{ color: '#64748b' }}>Role: <strong>{user.role}</strong> • Connected via Spring Cloud API Gateway</p>
        </div>
        <Link to="/courses" className="btn btn-primary">
          {user.role === 'STUDENT' ? 'Browse Courses' : 'Manage Courses'}
        </Link>
      </div>

      <div className="grid-4">
        <div className="stat-card">
          <div className="stat-label">Total Courses</div>
          <div className="stat-value">{loading ? '...' : stats.courses}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">{user.role === 'STUDENT' ? 'My Enrollments' : 'Total Enrollments'}</div>
          <div className="stat-value">{loading ? '...' : stats.enrollments}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Certificates Issued</div>
          <div className="stat-value">{loading ? '...' : stats.certificates}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Kafka Events Logged</div>
          <div className="stat-value">{loading ? '...' : stats.notifications}</div>
        </div>
      </div>

      <div className="card">
        <h3 style={{ marginBottom: '0.85rem' }}>
          {user.role === 'STUDENT' ? 'My Learning Progress' : 'Recent Student Enrollments'}
        </h3>
        {myEnrollments.length === 0 ? (
          <p style={{ color: '#64748b' }}>
            No enrollments yet. Head to <Link to="/courses" style={{ color: '#2563eb', fontWeight: 600 }}>Courses</Link> to get started.
          </p>
        ) : (
          <div className="grid-2">
            {myEnrollments.map((enr) => (
              <div key={enr.id} className="card" style={{ marginBottom: 0 }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                  <strong>{enr.courseTitle}</strong>
                  <span className="role-badge STUDENT">{enr.status}</span>
                </div>
                <p style={{ fontSize: '0.85rem', color: '#64748b', marginTop: '0.25rem' }}>
                  Student: {enr.studentName} • Progress: {enr.progressPercentage}%
                </p>
                <div className="progress-bar-bg">
                  <div className="progress-bar-fill" style={{ width: `${enr.progressPercentage}%` }} />
                </div>
                <Link to={`/courses/${enr.courseId}`} className="btn btn-outline btn-sm" style={{ marginTop: '0.5rem' }}>
                  Open Course
                </Link>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
