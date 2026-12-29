export interface DashboardSummary {
  totalAlerts: number;
  criticalAlerts: number;
  majorAlerts: number;
  minorAlerts: number;
  infoAlerts: number;
  activeAlerts: number;
  resolvedAlerts: number;
  slaBreached: number;
  unassignedAlerts: number;
}

export interface DepartmentStats {
  departmentName: string;
  alertCount: number;
}
