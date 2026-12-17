import React, { useEffect, useState } from 'react';
import axiosClient from '../api/axiosClient';

export default function CoursesPage() {
  const [courses, setCourses] = useState([]);
  const [form, setForm] = useState({ courseCode: '', title: '', department: 'CSE', facultyName: '', credits: 4 });
  const [enroll, setEnroll] = useState({ studentId: '', courseId: '' });
  const [msg, setMsg] = useState('');

  const loadCourses = async () => {
    const { data } = await axiosClient.get('/courses');
    setCourses(data);
  };

  useEffect(() => { loadCourses(); }, []);

  const addCourse = async (e) => {
    e.preventDefault();
    await axiosClient.post('/courses', { ...form, credits: Number(form.credits) });
    setForm({ courseCode: '', title: '', department: 'CSE', facultyName: '', credits: 4 });
    setMsg('Course created.');
    loadCourses();
  };

  const enrollStudent = async (e) => {
    e.preventDefault();
    await axiosClient.post('/enrollments', { studentId: Number(enroll.studentId), courseId: Number(enroll.courseId) });
    setMsg(`Enrolled Student #${enroll.studentId} in Course #${enroll.courseId}.`);
    setEnroll({ studentId: '', courseId: '' });
  };

  return (
    <div className="container">
      <h2>Courses, Faculty &amp; Enrollment</h2>
      {msg && <div className="alert-ok">{msg}</div>}
      <div className="card">
        <h3>Add Course</h3>
        <form onSubmit={addCourse} className="grid-form">
          <input placeholder="Code (e.g. CS301)" value={form.courseCode} onChange={(e) => setForm({ ...form, courseCode: e.target.value })} required />
          <input placeholder="Course Title" value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} required />
          <input placeholder="Department" value={form.department} onChange={(e) => setForm({ ...form, department: e.target.value })} required />
          <input placeholder="Faculty Name" value={form.facultyName} onChange={(e) => setForm({ ...form, facultyName: e.target.value })} required />
          <input type="number" min="1" max="6" value={form.credits} onChange={(e) => setForm({ ...form, credits: e.target.value })} required />
          <button type="submit">Create Course</button>
        </form>
      </div>
      <div className="card">
        <h3>Enroll Student in Course</h3>
        <form onSubmit={enrollStudent} className="grid-form">
          <input type="number" placeholder="Student ID" value={enroll.studentId} onChange={(e) => setEnroll({ ...enroll, studentId: e.target.value })} required />
          <input type="number" placeholder="Course ID" value={enroll.courseId} onChange={(e) => setEnroll({ ...enroll, courseId: e.target.value })} required />
          <button type="submit">Enroll</button>
        </form>
      </div>
      <div className="card">
        <table>
          <thead><tr><th>ID</th><th>Code</th><th>Title</th><th>Department</th><th>Faculty</th><th>Credits</th></tr></thead>
          <tbody>
            {courses.map((c) => (
              <tr key={c.id}>
                <td>{c.id}</td><td>{c.courseCode}</td><td>{c.title}</td><td>{c.department}</td><td>{c.facultyName}</td><td>{c.credits}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
