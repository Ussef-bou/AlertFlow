import { useEffect, useState } from "react";
import { PageContainer } from "../components/layout/PageContainer";
import { KpiCard } from "../components/dashboard/KpiCard";
import { DepartmentBreakdown } from "../components/dashboard/DepartmentBreakdown";
import { RecentAlerts } from "../components/dashboard/RecentAlerts";
import { useDashboardOverview } from "../hooks/useDashboardOverview";
import { useRealtimeAlerts } from "../hooks/useRealtimeAlerts";
import { alertsApi } from "../services/alertsApi";
import type { Alert } from "../types/alert";

export function DashboardPage() {
  const { summary, departments, loading, error } = useDashboardOverview();
  const [recentAlerts, setRecentAlerts] = useState<Alert[]>([]);
  const latestRealtimeAlert = useRealtimeAlerts();

  useEffect(() => {
    alertsApi.list({ page: 0, size: 5 }).then((page) => setRecentAlerts(page.content));
  }, [latestRealtimeAlert]);

  if (loading && !summary) {
    return (
      <PageContainer>
        <p className="text-sm text-gray-400">Loading dashboard...</p>
      </PageContainer>
    );
  }

  if (error) {
    return (
      <PageContainer>
        <p className="text-sm text-red-600">Could not load dashboard data: {error}</p>
      </PageContainer>
    );
  }

  return (
    <PageContainer>
      {latestRealtimeAlert && (
        <div className="mb-4 rounded border border-accent/30 bg-blue-50 px-3 py-2 text-sm text-accent">
          New update on alert "{latestRealtimeAlert.title}"
        </div>
      )}

      <div className="grid grid-cols-2 gap-3 sm:grid-cols-3 lg:grid-cols-5">
        <KpiCard label="Total alerts" value={summary?.totalAlerts ?? 0} />
        <KpiCard label="Critical" value={summary?.criticalAlerts ?? 0} tone="critical" />
        <KpiCard label="Active" value={summary?.activeAlerts ?? 0} />
        <KpiCard label="SLA breached" value={summary?.slaBreached ?? 0} tone="warning" />
        <KpiCard label="Unassigned" value={summary?.unassignedAlerts ?? 0} tone="warning" />
      </div>

      <div className="mt-4 grid grid-cols-1 gap-4 lg:grid-cols-2">
        <DepartmentBreakdown data={departments} />
        <RecentAlerts alerts={recentAlerts} />
      </div>
    </PageContainer>
  );
}
