import { useEffect, useState } from "react";
import { dashboardApi } from "../services/dashboardApi";
import type { DashboardSummary, DepartmentStats } from "../types/dashboard";

export function useDashboardOverview() {
  const [summary, setSummary] = useState<DashboardSummary | null>(null);
  const [departments, setDepartments] = useState<DepartmentStats[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let cancelled = false;

    async function load() {
      try {
        setLoading(true);
        const [summaryData, departmentData] = await Promise.all([
          dashboardApi.getSummary(),
          dashboardApi.getDepartmentStats()
        ]);
        if (!cancelled) {
          setSummary(summaryData);
          setDepartments(departmentData);
          setError(null);
        }
      } catch (e) {
        if (!cancelled) setError(e instanceof Error ? e.message : "Failed to load dashboard data");
      } finally {
        if (!cancelled) setLoading(false);
      }
    }

    load();
    const interval = setInterval(load, 15000);
    return () => {
      cancelled = true;
      clearInterval(interval);
    };
  }, []);

  return { summary, departments, loading, error };
}
