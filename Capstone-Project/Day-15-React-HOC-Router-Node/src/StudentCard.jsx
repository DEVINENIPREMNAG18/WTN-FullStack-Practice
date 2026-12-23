import React from 'react';

export function StudentCard({ studentId, studentName, department, marks }) {
  const status = marks >= 40 ? 'PASS' : 'FAIL';
  return (
    <div style={{ border: '1px solid #cbd5e1', borderRadius: '8px', padding: '12px', margin: '8px 0' }}>
      <h3>{studentName} (ID: {studentId})</h3>
      <p>Department: {department}</p>
      <p>Marks: {marks} — <strong>{status}</strong></p>
    </div>
  );
}
