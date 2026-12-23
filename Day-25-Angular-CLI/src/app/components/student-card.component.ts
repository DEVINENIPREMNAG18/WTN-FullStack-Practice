import { Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Student } from '../models/student.model';

@Component({
  selector: 'app-student-card',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="student-card" [ngClass]="{ 'pass': student.marks >= 40, 'fail': student.marks < 40 }">
      <h3>{{ student.studentName | uppercase }}</h3>
      <p>ID: {{ student.studentId }} | Dept: {{ student.department }}</p>
      <p>Marks: {{ student.marks | number:'1.0-1' }}</p>
      <button (click)="select.emit(student)">View Details</button>
    </div>
  `,
  styles: [`
    .student-card { border: 1px solid #cbd5e1; border-radius: 8px; padding: 12px; margin-bottom: 10px; }
    .pass { border-left: 4px solid #059669; }
    .fail { border-left: 4px solid #dc2626; }
  `]
})
export class StudentCardComponent implements OnInit, OnChanges, OnDestroy {
  @Input({ required: true }) student!: Student;
  @Output() select = new EventEmitter<Student>();

  ngOnInit(): void {
    console.log('[Angular Lifecycle] ngOnInit:', this.student?.studentName);
  }

  ngOnChanges(changes: SimpleChanges): void {
    console.log('[Angular Lifecycle] ngOnChanges:', changes);
  }

  ngOnDestroy(): void {
    console.log('[Angular Lifecycle] ngOnDestroy:', this.student?.studentName);
  }
}
