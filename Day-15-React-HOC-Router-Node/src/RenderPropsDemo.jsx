import React, { useState } from 'react';

export function DataProvider({ render }) {
  const [students] = useState([
    { id: 1, name: 'Ananya', dept: 'CSE', marks: 91 },
    { id: 2, name: 'Prem Nag', dept: 'ECE', marks: 88 },
    { id: 3, name: 'Karthik', dept: 'IT', marks: 76 }
  ]);
  return render(students);
}

export function RenderPropsDemo() {
  return (
    <DataProvider
      render={(students) => (
        <ul>
          {students.map((s) => (
            <li key={s.id}>{s.name} ({s.dept}) — {s.marks} marks</li>
          ))}
        </ul>
      )}
    />
  );
}
