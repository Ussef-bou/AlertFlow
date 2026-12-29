import { api } from "./api";
import type { DashboardSummary, DepartmentStats } from "../types/dashboard";
import type { Alert } from "../types/alert";
import type { ServiceStatus, KafkaLag } from "../types/service";

export const dashboardApi = {
  getSummary: () => api.request<DashboardSummary>("/api/dashboard/summary"),
  getDepartmentStats: () => api.request<DepartmentStats[]>("/api/dashboard/departments"),
  getSlaBreached: () => api.request<Alert[]>("/api/dashboard/sla"),
  getServices: () => api.request<ServiceStatus[]>("/api/dashboard/services"),
  getKafkaLag: () => api.request<KafkaLag[]>("/api/dashboard/kafka")
};
