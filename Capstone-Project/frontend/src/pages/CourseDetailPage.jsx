import React, { useEffect, useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import api from '../api/client';
import { useAuth } from '../context/AuthContext';

export default function CourseDetailPage() {
  const { id } = useParams();
  const { user } = useAuth();
  const [course, setCourse] = useState(null);
  const [tab, setTab] = useState('materials');
  const [materials, setMaterials] = useState([]);
  const [assessments, setAssessments] = useState([]);
  const [feedbacks, setFeedbacks] = useState([]);
  const [enrollment, setEnrollment] = useState(null);
  const [msg, setMsg] = useState('');
  const [error, setError] = useState('');

  // Forms
  const [matForm, setMatForm] = useState({ title: '', description: '', contentType: 'VIDEO', contentUrl: '' });
  const [uploadFile, setUploadFile] = useState(null);
  const [assessForm, setAssessForm] = useState({ title: '', type: 'QUIZ', description: '', totalMarks: 100, passingMarks: 60 });
  const [quizScore, setQuizScore] = useState(85);
  const [submissionText, setSubmissionText] = useState('');
  const [fbForm, setFbForm] = useState({ rating: 5, comment: '' });

  const loadAll = async () => {
    try {
      const [cRes, mRes, aRes, fRes] = await Promise.all([
        api.get(`/api/courses/${id}`),
        api.get(`/api/content/course/${id}`),
        api.get(`/api/assessments/course/${id}`),
        api.get(`/api/courses/${id}/feedback`)
      ]);
      setCourse(cRes.data);
      setMaterials(mRes.data || []);
      setAssessments(aRes.data || []);
      setFeedbacks(fRes.data || []);

      if (user.role === 'STUDENT') {
        const eRes = await api.get(`/api/enrollments/student/${user.userId}`);
        const match = (eRes.data || []).find((e) => String(e.courseId) === String(id));
        setEnrollment(match || null);
      }
    } catch (err) {
      setError('Failed to load course workspace.');
    }
  };

  useEffect(() => {
    loadAll();
  }, [id]);

  const handleAddMaterial = async (e) => {
    e.preventDefault();
    setMsg('');
    setError('');
    try {
      if (uploadFile) {
        const fd = new FormData();
        fd.append('courseId', id);
        fd.append('title', matForm.title);
        fd.append('description', matForm.description);
        fd.append('contentType', matForm.contentType);
        fd.append('file', uploadFile);
        await api.post('/api/content/upload', fd, { headers: { 'Content-Type': 'multipart/form-data' } });
      } else {
        await api.post('/api/content', { ...matForm, courseId: Number(id) });
      }
      setMatForm({ title: '', description: '', contentType: 'VIDEO', contentUrl: '' });
      setUploadFile(null);
      setMsg('Learning material uploaded!');
      loadAll();
    } catch (err) {
      setError('Material upload failed.');
    }
  };

  const handleCreateAssessment = async (e) => {
    e.preventDefault();
    setMsg('');
    setError('');
    try {
      await api.post('/api/assessments', {
        ...assessForm,
        courseId: Number(id),
        courseTitle: course?.title
      });
      setAssessForm({ title: '', type: 'QUIZ', description: '', totalMarks: 100, passingMarks: 60 });
      setMsg('Assessment created!');
      loadAll();
    } catch (err) {
      setError('Could not create assessment.');
    }
  };

  const handleSubmitAssessment = async (assessment) => {
    setMsg('');
    setError('');
    try {
      const payload = {
        studentId: user.userId,
        studentName: user.fullName,
        submissionText: submissionText || 'Completed online quiz attempt',
        score: assessment.type === 'QUIZ' ? Number(quizScore) : 90
      };
      const { data } = await api.post(`/api/assessments/${assessment.id}/submit`, payload);
      setSubmissionText('');
      setMsg(
        data.passed
          ? `Passed with score ${data.score}/${assessment.totalMarks}! Kafka triggered automatic Certificate Generation.`
          : `Submitted with score ${data.score}/${assessment.totalMarks}.`
      );
    } catch (err) {
      setError('Submission failed.');
    }
  };

  const handleUpdateProgress = async (pct) => {
    if (!enrollment) return;
    setMsg('');
    try {
      const { data } = await api.patch(`/api/enrollments/${enrollment.id}/progress?percentage=${pct}`);
      setEnrollment(data);
      setMsg(
        pct === 100
          ? 'Progress reached 100% (COMPLETED)! Kafka triggered automatic Certificate Generation.'
          : `Progress updated to ${pct}%.`
      );
    } catch (err) {
      setError('Could not update progress.');
    }
  };

  const handleAddFeedback = async (e) => {
    e.preventDefault();
    setMsg('');
    try {
      await api.post(`/api/courses/${id}/feedback`, {
        studentId: user.userId,
        studentName: user.fullName,
        rating: Number(fbForm.rating),
        comment: fbForm.comment
      });
      setFbForm({ rating: 5, comment: '' });
      setMsg('Feedback submitted!');
      loadAll();
    } catch (err) {
      setError('Could not submit feedback.');
    }
  };

  if (!course) {
    return <div className="container"><p>Loading course...</p></div>;
  }

  return (
    <div className="container">
      <Link to="/courses" style={{ color: '#2563eb', fontSize: '0.9rem', fontWeight: 600 }}>← Back to Courses</Link>
      <div className="card" style={{ marginTop: '0.75rem' }}>
        <div className="page-header" style={{ marginBottom: '0.5rem' }}>
          <div>
            <h1>{course.title}</h1>
            <p style={{ color: '#64748b' }}>
              {course.category} • {course.level} • {course.durationHours} hrs • Instructor: {course.instructorName} • Avg Rating: {course.averageRating} / 5
            </p>
          </div>
        </div>
        <p>{course.description}</p>

        {user.role === 'STUDENT' && enrollment && (
          <div style={{ marginTop: '1rem', paddingTop: '1rem', borderTop: '1px solid #e2e8f0' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '0.5rem' }}>
              <strong>Your Progress: {enrollment.progressPercentage}% ({enrollment.status})</strong>
              <div style={{ display: 'flex', gap: '0.4rem' }}>
                {[25, 50, 75, 100].map((pct) => (
                  <button key={pct} className="btn btn-outline btn-sm" onClick={() => handleUpdateProgress(pct)}>
                    {pct}%
                  </button>
                ))}
              </div>
            </div>
            <div className="progress-bar-bg">
              <div className="progress-bar-fill" style={{ width: `${enrollment.progressPercentage}%` }} />
            </div>
          </div>
        )}
      </div>

      {msg && <div className="alert alert-success">{msg}</div>}
      {error && <div className="alert alert-error">{error}</div>}

      <div className="tabs">
        <button className={`tab-btn ${tab === 'materials' ? 'active' : ''}`} onClick={() => setTab('materials')}>
          Materials ({materials.length})
        </button>
        <button className={`tab-btn ${tab === 'assessments' ? 'active' : ''}`} onClick={() => setTab('assessments')}>
          Quizzes & Assignments ({assessments.length})
        </button>
        <button className={`tab-btn ${tab === 'feedback' ? 'active' : ''}`} onClick={() => setTab('feedback')}>
          Feedback & Ratings ({feedbacks.length})
        </button>
      </div>

      {tab === 'materials' && (
        <div>
          {(user.role === 'INSTRUCTOR' || user.role === 'ADMIN') && (
            <div className="card">
              <h3 style={{ marginBottom: '0.75rem' }}>Upload Video or Document</h3>
              <form onSubmit={handleAddMaterial}>
                <div className="grid-2">
                  <div className="form-group">
                    <label>Title</label>
                    <input value={matForm.title} onChange={(e) => setMatForm({ ...matForm, title: e.target.value })} required />
                  </div>
                  <div className="form-group">
                    <label>Type</label>
                    <select value={matForm.contentType} onChange={(e) => setMatForm({ ...matForm, contentType: e.target.value })}>
                      <option value="VIDEO">Video</option>
                      <option value="DOCUMENT">Document (PDF/DOC)</option>
                      <option value="SLIDES">Slides</option>
                    </select>
                  </div>
                  <div className="form-group">
                    <label>Video/Doc URL (optional if uploading file)</label>
                    <input value={matForm.contentUrl} onChange={(e) => setMatForm({ ...matForm, contentUrl: e.target.value })} placeholder="https://..." />
                  </div>
                  <div className="form-group">
                    <label>Or Upload Local File</label>
                    <input type="file" onChange={(e) => setUploadFile(e.target.files[0])} />
                  </div>
                </div>
                <button className="btn btn-primary btn-sm">Add Material</button>
              </form>
            </div>
          )}
          <div className="grid-2">
            {materials.map((m) => (
              <div key={m.id} className="card">
                <span className="role-badge">{m.contentType}</span>
                <h3 style={{ marginTop: '0.4rem' }}>{m.title}</h3>
                <p style={{ color: '#64748b', fontSize: '0.88rem', margin: '0.3rem 0 0.7rem' }}>{m.description || 'Course learning resource'}</p>
                {m.contentUrl && (
                  <a
                    href={m.contentUrl.startsWith('http') ? m.contentUrl : `http://localhost:8084${m.contentUrl}`}
                    target="_blank"
                    rel="noreferrer"
                    className="btn btn-outline btn-sm"
                  >
                    Open / Download
                  </a>
                )}
              </div>
            ))}
          </div>
        </div>
      )}

      {tab === 'assessments' && (
        <div>
          {(user.role === 'INSTRUCTOR' || user.role === 'ADMIN') && (
            <div className="card">
              <h3 style={{ marginBottom: '0.75rem' }}>Create Assignment or Online Quiz</h3>
              <form onSubmit={handleCreateAssessment}>
                <div className="grid-2">
                  <div className="form-group">
                    <label>Title</label>
                    <input value={assessForm.title} onChange={(e) => setAssessForm({ ...assessForm, title: e.target.value })} placeholder="e.g., Java Core Quiz 1" required />
                  </div>
                  <div className="form-group">
                    <label>Type</label>
                    <select value={assessForm.type} onChange={(e) => setAssessForm({ ...assessForm, type: e.target.value })}>
                      <option value="QUIZ">Online Quiz</option>
                      <option value="ASSIGNMENT">Assignment</option>
                    </select>
                  </div>
                  <div className="form-group">
                    <label>Total Marks</label>
                    <input type="number" value={assessForm.totalMarks} onChange={(e) => setAssessForm({ ...assessForm, totalMarks: Number(e.target.value) })} />
                  </div>
                  <div className="form-group">
                    <label>Passing Marks</label>
                    <input type="number" value={assessForm.passingMarks} onChange={(e) => setAssessForm({ ...assessForm, passingMarks: Number(e.target.value) })} />
                  </div>
                </div>
                <div className="form-group">
                  <label>Instructions</label>
                  <textarea rows="2" value={assessForm.description} onChange={(e) => setAssessForm({ ...assessForm, description: e.target.value })} />
                </div>
                <button className="btn btn-primary btn-sm">Create Assessment</button>
              </form>
            </div>
          )}

          {assessments.map((a) => (
            <div key={a.id} className="card">
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                <h3>{a.title}</h3>
                <span className="role-badge INSTRUCTOR">{a.type}</span>
              </div>
              <p style={{ color: '#64748b', fontSize: '0.88rem', margin: '0.3rem 0' }}>
                Total Marks: {a.totalMarks} • Passing Marks: {a.passingMarks}
              </p>
              <p style={{ marginBottom: '0.75rem' }}>{a.description}</p>
              {user.role === 'STUDENT' && (
                <div style={{ display: 'flex', gap: '0.75rem', alignItems: 'center', flexWrap: 'wrap' }}>
                  {a.type === 'QUIZ' ? (
                    <>
                      <label style={{ fontSize: '0.85rem', fontWeight: 600 }}>Quiz Score:</label>
                      <input
                        type="number"
                        min="0"
                        max={a.totalMarks}
                        value={quizScore}
                        onChange={(e) => setQuizScore(e.target.value)}
                        style={{ width: '90px', padding: '0.4rem', borderRadius: '6px', border: '1px solid #cbd5e1' }}
                      />
                    </>
                  ) : (
                    <input
                      placeholder="Paste your assignment answer or GitHub link..."
                      value={submissionText}
                      onChange={(e) => setSubmissionText(e.target.value)}
                      style={{ flex: 1, padding: '0.45rem', borderRadius: '6px', border: '1px solid #cbd5e1' }}
                    />
                  )}
                  <button className="btn btn-success btn-sm" onClick={() => handleSubmitAssessment(a)}>
                    Submit & Evaluate
                  </button>
                </div>
              )}
            </div>
          ))}
        </div>
      )}

      {tab === 'feedback' && (
        <div>
          <div className="card">
            <h3 style={{ marginBottom: '0.75rem' }}>Leave Feedback & Rating</h3>
            <form onSubmit={handleAddFeedback}>
              <div className="grid-2">
                <div className="form-group">
                  <label>Rating (1 to 5)</label>
                  <select value={fbForm.rating} onChange={(e) => setFbForm({ ...fbForm, rating: e.target.value })}>
                    <option value="5">5 — Excellent</option>
                    <option value="4">4 — Good</option>
                    <option value="3">3 — Average</option>
                    <option value="2">2 — Fair</option>
                    <option value="1">1 — Poor</option>
                  </select>
                </div>
                <div className="form-group">
                  <label>Comment</label>
                  <input value={fbForm.comment} onChange={(e) => setFbForm({ ...fbForm, comment: e.target.value })} placeholder="Share your review..." required />
                </div>
              </div>
              <button className="btn btn-primary btn-sm">Submit Review</button>
            </form>
          </div>
          {feedbacks.map((fb) => (
            <div key={fb.id} className="card">
              <strong>{fb.studentName || `Student #${fb.studentId}`}</strong> — {'★'.repeat(fb.rating)}{'☆'.repeat(5 - fb.rating)}
              <p style={{ marginTop: '0.35rem', color: '#334155' }}>{fb.comment}</p>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
