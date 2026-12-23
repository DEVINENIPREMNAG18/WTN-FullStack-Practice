// Day 24 — TypeScript Fundamentals: Types, Interfaces, Classes, Inheritance, Arrays

interface AcademicRecord {
  calculateGrade(): string;
}

class Person {
  constructor(
    public name: string,
    public email: string
  ) {}

  getContactInfo(): string {
    return `${this.name} <${this.email}>`;
  }
}

class Student extends Person implements AcademicRecord {
  constructor(
    public studentId: number,
    name: string,
    email: string,
    public department: string,
    public marks: number
  ) {
    super(name, email);
  }

  calculateGrade(): string {
    if (this.marks >= 90) return "A+";
    if (this.marks >= 80) return "A";
    if (this.marks >= 70) return "B";
    if (this.marks >= 40) return "C";
    return "F";
  }

  displayDetails(): void {
    console.log(
      `ID: ${this.studentId} | Name: ${this.name} | Dept: ${this.department} | Marks: ${this.marks} | Grade: ${this.calculateGrade()}`
    );
  }
}

const students: Student[] = [
  new Student(101, "Prem Nag", "prem@lms.edu", "ECE", 92),
  new Student(102, "Ananya Rao", "ananya@lms.edu", "CSE", 86),
  new Student(103, "Karthik Reddy", "karthik@lms.edu", "IT", 74),
  new Student(104, "Sneha Nair", "sneha@lms.edu", "ECE", 95),
  new Student(105, "Vikram Das", "vikram@lms.edu", "MECH", 68)
];

console.log("=== Student Directory (TypeScript) ===");
for (const student of students) {
  student.displayDetails();
}

const topScorers: Student[] = students.filter((s) => s.marks >= 85);
console.log(`\nTop Scorers (>=85): ${topScorers.map((s) => s.name).join(", ")}`);
