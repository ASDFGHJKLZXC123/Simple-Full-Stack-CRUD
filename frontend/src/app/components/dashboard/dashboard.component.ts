import { Component, OnInit } from '@angular/core';

import { DashboardSummary } from '../../models/task.model';
import { TaskService } from '../../services/task.service';

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.scss']
})
export class DashboardComponent implements OnInit {
  summary: DashboardSummary | null = null;

  constructor(private taskService: TaskService) {}

  ngOnInit(): void {
    this.taskService.getDashboardSummary().subscribe(summary => this.summary = summary);
  }

  categoryEntries(): Array<{ key: string; value: number }> {
    if (!this.summary) {
      return [];
    }
    return Object.keys(this.summary.tasksByCategory).map(key => ({ key: key, value: this.summary!.tasksByCategory[key] }));
  }
}
