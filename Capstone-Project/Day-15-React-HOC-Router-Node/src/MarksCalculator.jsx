import React, { useState } from 'react';

export function MarksCalculator() {
  const [m1, setM1] = useState(80);
  const [m2, setM2] = useState(75);
  const [m3, setM3] = useState(90);

  const total = Number(m1) + Number(m2) + Number(m3);
  const avg = (total / 3).toFixed(2);
  const result = m1 >= 40 && m2 >= 40 && m3 >= 40 ? 'PASS' : 'FAIL';

  return (
    <div style={{ padding: '16px', border: '1px solid #e2e8f0', borderRadius: '8px' }}>
      <h2>Marks Calculator (useState)</h2>
      <input type="number" value={m1} onChange={(e) => setM1(e.target.value)} />
      <input type="number" value={m2} onChange={(e) => setM2(e.target.value)} />
      <input type="number" value={m3} onChange={(e) => setM3(e.target.value)} />
      <p>Total: {total} | Average: {avg} | Result: <strong>{result}</strong></p>
    </div>
  );
}
