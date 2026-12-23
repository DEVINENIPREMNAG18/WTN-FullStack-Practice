import React, { useEffect, useState } from 'react';
import api from '../api/client';
import { useAuth } from '../context/AuthContext';

export default function CertificatesPage() {
  const { user } = useAuth();
  const [certs, setCerts] = useState([]);
  const [notifications, setNotifications] = useState([]);
  const [verifyCode, setVerifyCode] = useState('');
  const [verified, setVerified] = useState(null);
  const [verifyErr, setVerifyErr] = useState('');

  useEffect(() => {
    async function load() {
      const [cRes, nRes] = await Promise.all([
        user.role === 'STUDENT'
          ? api.get(`/api/certificates/student/${user.userId}`)
          : api.get('/api/certificates'),
        api.get('/api/certificates/notifications')
      ]);
      setCerts(cRes.data || []);
      setNotifications(nRes.data || []);
    }
    load();
  }, [user]);

  const handleVerify = async (e) => {
    e.preventDefault();
    setVerified(null);
    setVerifyErr('');
    try {
      const { data } = await api.get(`/api/certificates/verify/${encodeURIComponent(verifyCode.trim())}`);
      setVerified(data);
    } catch {
      setVerifyErr('Certificate code not found.');
    }
  };

  return (
    <div className="container">
      <div className="page-header">
        <h1>Certificates & Kafka Event Log</h1>
      </div>

      <div className="card">
        <h3 style={{ marginBottom: '0.75rem' }}>Verify Certificate Authenticity</h3>
        <form onSubmit={handleVerify} style={{ display: 'flex', gap: '0.6rem', flexWrap: 'wrap' }}>
          <input
            value={verifyCode}
            onChange={(e) => setVerifyCode(e.target.value)}
            placeholder="Enter code e.g. LMS-2026-XXXXXXXX"
            style={{ flex: 1, minWidth: '240px', padding: '0.5rem 0.75rem', borderRadius: '8px', border: '1px solid #cbd5e1' }}
            required
          />
          <button className="btn btn-primary btn-sm">Verify</button>
        </form>
        {verified && (
          <div className="alert alert-success" style={{ marginTop: '0.8rem' }}>
            Valid Certificate: <strong>{verified.studentName}</strong> completed <strong>{verified.courseTitle}</strong> ({verified.certificateCode})
          </div>
        )}
        {verifyErr && <div className="alert alert-error" style={{ marginTop: '0.8rem' }}>{verifyErr}</div>}
      </div>

      <h2 style={{ marginBottom: '0.85rem' }}>Earned Certificates ({certs.length})</h2>
      {certs.length === 0 ? (
        <div className="card">
          <p style={{ color: '#64748b' }}>
            No certificates issued yet. Complete a course (100% progress) or pass an assessment quiz to trigger automatic Kafka certificate generation.
          </p>
        </div>
      ) : (
        <div className="grid-2" style={{ marginBottom: '1.5rem' }}>
          {certs.map((c) => (
            <div key={c.id} className="certificate-card">
              <p style={{ textTransform: 'uppercase', letterSpacing: '1.5px', fontSize: '0.78rem', color: '#92400e', fontWeight: 700 }}>
                Certificate of Completion
              </p>
              <h2 style={{ margin: '0.5rem 0' }}>{c.studentName}</h2>
              <p style={{ color: '#475569' }}>has successfully completed</p>
              <h3 style={{ margin: '0.35rem 0', color: '#1e3a8a' }}>{c.courseTitle}</h3>
              <div className="certificate-code">{c.certificateCode}</div>
              <p style={{ fontSize: '0.78rem', color: '#64748b', marginTop: '0.6rem' }}>
                Trigger: {c.triggerSource} • Issued: {new Date(c.issuedAt).toLocaleString()}
              </p>
            </div>
          ))}
        </div>
      )}

      <div className="card">
        <h3 style={{ marginBottom: '0.75rem' }}>Live Apache Kafka Event Feed ({notifications.length})</h3>
        {notifications.length === 0 ? (
          <p style={{ color: '#64748b' }}>No Kafka events logged yet.</p>
        ) : (
          <table className="table">
            <thead>
              <tr>
                <th>Topic</th>
                <th>Event Payload / Message</th>
                <th>Timestamp</th>
              </tr>
            </thead>
            <tbody>
              {notifications.map((n) => (
                <tr key={n.id}>
                  <td><span className="role-badge">{n.topic}</span></td>
                  <td style={{ fontFamily: 'monospace', fontSize: '0.82rem' }}>{n.message}</td>
                  <td>{new Date(n.receivedAt).toLocaleString()}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}
