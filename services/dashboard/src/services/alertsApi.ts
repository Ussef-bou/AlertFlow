import { api } from "./api";
import type { Alert, AlertDetails, AlertFilters, Page } from "../types/alert";

function buildQuery(filters: AlertFilters): string {
  const params = new URLSearchParams();
  if (filters.search) params.set("search", filters.search);
  if (filters.severity) params.set("severity", filters.severity);
  if (filters.department) params.set("department", filters.department);
  if (filters.status) params.set("status", filters.status);
  if (filters.unassigned !== undefined) params.set("unassigned", String(filters.unassigned));
  params.set("page", String(filters.page ?? 0));
  params.set("size", String(filters.size ?? 25));
  return params.toString();
}

export const alertsApi = {
  list: (filters: AlertFilters) => api.request<Page<Alert>>(`/api/dashboard/alerts?${buildQuery(filters)}`),
  listUnassigned: () => api.request<Alert[]>("/api/dashboard/alerts/unassigned"),
  getById: (id: string) => api.request<AlertDetails>(`/api/dashboard/alerts/${id}`)
};
