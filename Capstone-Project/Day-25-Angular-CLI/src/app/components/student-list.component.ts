import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Student } from '../models/student.model';
import { StudentCardComponent } from './student-card.component';

@Component({
  selector: 'app-student-list',
  standalone: true,
  imports: [CommonModule, FormsModule, StudentCardComponent],
  template: `
    <section>
      <h2>Student List (Angular @for, @if, ngModel & Pipes)</h2>
      <input [(ngModel)]="departmentFilter" placeholder="Filter by department (e.g. ECE, CSE)..." />

      @if (filteredStudents.length === 0) {
        <p>No students match "{{ departmentFilter }}".</p>
      } @else {
        @for (s of filteredStudents; track s.studentId) {
          <app-student-card [student]="s" (select)="onSelect($event)" />
        }
      }

      @if (selectedStudent) {
        <div><strong>Selected:</strong> {{ selectedStudent.studentName }} ({{ selectedStudent.email }})</div>
      }
    </section>
  `
})
export class StudentListComponent implements OnInit {
  departmentFilter = '';
  selectedStudent: Student | null = null;
  students: Student[] = [];

  ngOnInit(): void {
    this.students = [
      { studentId: 101, studentName: 'Prem Nag', department: 'ECE', email: 'prem@lms.edu', marks: 92 },
      { studentId: 102, studentName: 'Ananya Rao', department: 'CSE', email: 'ananya@lms.edu', marks: 88 },
      { studentId: 103, studentName: 'Karthik Reddy', department: 'IT', email: 'karthik@lms.edu', marks: 75 }
    ];
  }

  get filteredStudents(): Student[] {
    const q = this.departmentFilter.trim().toLowerCase();
    return q ? this.students.filter((s) => s.department.toLowerCase().includes(q)) : this.students;
  }

  onSelect(student: Student): void {
    this.selectedStudent = student;
  }
}
