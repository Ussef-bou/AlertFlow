export type Severity = "INFO" | "MINOR" | "MAJOR" | "CRITICAL";

export interface Alert {
  id: string;
  title: string;
  departmentName: string | null;
  severity: Severity | null;
  tier: string | null;
  status: string;
  assignedToName: string | null;
  unassigned: boolean;
  receivedAt: string;
  slaDurationSeconds: number | null;
  slaStartedAt: string | null;
  slaBreached: boolean | null;
}

export interface Page<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface ClassificationDetails {
  severity: string;
  confidence: number;
  modelVersion: string;
  usedFallback: boolean;
  topFeatures: Record<string, number>;
}

export interface DecisionDetails {
  severity: string | null;
  criticalityLevelApplied: string | null;
  correlatedApplied: boolean | null;
  tier: string | null;
  assignedToName: string | null;
  escalationLevel: number;
  status: string;
}

export interface Sla {
  durationSeconds: number | null;
  startedAt: string | null;
  remainingSeconds: number;
  breached: boolean;
  status: "NOT_STARTED" | "ON_TRACK" | "BREACHED" | "CLOSED";
}

export interface Assignment {
  assignedToName: string | null;
  escalationLevel: number;
  outcome: string;
  assignedAt: string;
  outcomeAt: string | null;
}

export interface NotificationEntry {
  recipientName: string | null;
  channel: string;
  status: string;
  createdAt: string;
  sentAt: string | null;
}

export interface TimelineEvent {
  eventType: string;
  label: string;
  occurredAt: string | null;
  detail: string | null;
}

export interface AlertDetails {
  id: string;
  title: string;
  description: string | null;
  departmentName: string | null;
  sourceName: string | null;
  status: string;
  receivedAt: string;
  classification: ClassificationDetails | null;
  decision: DecisionDetails;
  sla: Sla;
  assignments: Assignment[];
  notifications: NotificationEntry[];
  timeline: TimelineEvent[];
}

export interface AlertFilters {
  search?: string;
  severity?: string;
  department?: string;
  status?: string;
  unassigned?: boolean;
  page?: number;
  size?: number;
}
