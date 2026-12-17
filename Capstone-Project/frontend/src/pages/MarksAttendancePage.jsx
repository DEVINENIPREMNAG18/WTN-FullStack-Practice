import React, { useState } from 'react';
import axiosClient from '../api/axiosClient';

export default function MarksAttendancePage() {
  const [markForm, setMarkForm] = useState({ studentId: '', courseCode: '', internalMarks: 30, externalMarks: 50 });
  const [attForm, setAttForm] = useState({ studentId: '', courseCode: '', present: true });
  const [reportStudentId, setReportStudentId] = useState('1');
  const [report, setReport] = useState(null);
  const [msg, setMsg] = useState('');

  const saveMark = async (e) => {
    e.preventDefault();
    await axiosClient.post('/marks', {
      studentId: Number(markForm.studentId),
      courseCode: markForm.courseCode,
      internalMarks: Number(markForm.internalMarks),
      externalMarks: Number(markForm.externalMarks),
    });
    setMsg('Marks recorded successfully.');
  };

  const saveAttendance = async (e) => {
    e.preventDefault();
    await axiosClient.post('/attendance', {
      studentId: Number(attForm.studentId),
      courseCode: attForm.courseCode,
      present: attForm.present === true || attForm.present === 'true',
    });
    setMsg('Attendance recorded.');
  };

  const fetchReport = async () => {
    const { data } = await axiosClient.get(`/reports/student/${reportStudentId}`);
    setReport(data);
  };

  return (
    <div className="container">
      <h2>Marks, Attendance &amp; Academic Performance</h2>
      {msg && <div className="alert-ok">{msg}</div>}
      <div className="card">
        <h3>Enter Internal (max 40) &amp; External (max 60) Marks</h3>
        <form onSubmit={saveMark} className="grid-form">
          <input type="number" placeholder="Student ID" value={markForm.studentId} onChange={(e) => setMarkForm({ ...markForm, studentId: e.target.value })} required />
          <input placeholder="Course Code (e.g. CS301)" value={markForm.courseCode} onChange={(e) => setMarkForm({ ...markForm, courseCode: e.target.value })} required />
          <input type="number" min="0" max="40" placeholder="Internal" value={markForm.internalMarks} onChange={(e) => setMarkForm({ ...markForm, internalMarks: e.target.value })} required />
          <input type="number" min="0" max="60" placeholder="External" value={markForm.externalMarks} onChange={(e) => setMarkForm({ ...markForm, externalMarks: e.target.value })} required />
          <button type="submit">Save Marks</button>
        </form>
      </div>

      <div className="card">
        <h3>Mark Attendance</h3>
        <form onSubmit={saveAttendance} className="grid-form">
          <input type="number" placeholder="Student ID" value={attForm.studentId} onChange={(e) => setAttForm({ ...attForm, studentId: e.target.value })} required />
          <input placeholder="Course Code" value={attForm.courseCode} onChange={(e) => setAttForm({ ...attForm, courseCode: e.target.value })} required />
          <select value={attForm.present} onChange={(e) => setAttForm({ ...attForm, present: e.target.value === 'true' })}>
            <option value="true">Present</option>
            <option value="false">Absent</option>
          </select>
          <button type="submit">Record Attendance</button>
        </form>
      </div>

      <div className="card">
        <h3>Academic Performance Report</h3>
        <div style={{ display: 'flex', gap: 8, marginBottom: 12 }}>
          <input type="number" placeholder="Student ID" value={reportStudentId} onChange={(e) => setReportStudentId(e.target.value)} />
          <button onClick={fetchReport}>Generate Report</button>
        </div>
        {report && (
          <div>
            <p>
              <strong>Subjects:</strong> {report.subjectsEvaluated} · <strong>Average:</strong> {report.averagePercentage}% ·
              <strong> Estimated CGPA:</strong> {report.estimatedCgpa} · <strong>Attendance:</strong> {report.attendancePercentage}%
            </p>
            <table>
              <thead><tr><th>Course</th><th>Internal</th><th>External</th><th>Total</th><th>Grade</th></tr></thead>
              <tbody>
                {(report.marks || []).map((m) => (
                  <tr key={m.id}>
                    <td>{m.courseCode}</td><td>{m.internalMarks}</td><td>{m.externalMarks}</td><td>{m.totalMarks}</td><td><span className="badge">{m.grade}</span></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
