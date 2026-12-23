const http = require('http');

const students = [
  { studentId: 101, studentName: 'Prem Nag', department: 'ECE', email: 'prem@lms.edu', marks: 92 },
  { studentId: 102, studentName: 'Ananya Rao', department: 'CSE', email: 'ananya@lms.edu', marks: 89 },
  { studentId: 103, studentName: 'Ravi Kumar', department: 'IT', email: 'ravi@lms.edu', marks: 84 }
];

const server = http.createServer((req, res) => {
  res.setHeader('Content-Type', 'application/json');
  if (req.url === '/students' && req.method === 'GET') {
    res.writeHead(200);
    res.end(JSON.stringify(students));
  } else {
    res.writeHead(200);
    res.end(JSON.stringify({ message: 'WTN Node.js HTTP Server Running', endpoint: '/students' }));
  }
});

const PORT = 4000;
server.listen(PORT, () => {
  console.log(`Node.js student JSON server running at http://localhost:${PORT}/students`);
});
